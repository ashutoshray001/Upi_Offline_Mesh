package upi_offline_mesh.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import upi_offline_mesh.model.Account;
import upi_offline_mesh.model.MeshPacket;
import upi_offline_mesh.model.PaymentInstruction;
import upi_offline_mesh.model.Transaction;
import upi_offline_mesh.repository.AccountRepository;
import upi_offline_mesh.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class MeshSettlementService {

    private final CryptoService cryptoService;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final int defaultTtl;

    public MeshSettlementService(CryptoService cryptoService,
                                 AccountRepository accountRepository,
                                 TransactionRepository transactionRepository,
                                 @Value("${mesh.packet.default-ttl:5}") int defaultTtl) {
        this.cryptoService = cryptoService;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.defaultTtl = defaultTtl;
    }

    public MeshPacket createAndHopPacket(String senderUpi, String receiverUpi, BigDecimal amount, List<String> relayNodes) {
        String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String nonce = UUID.randomUUID().toString();

        PaymentInstruction instruction = new PaymentInstruction(
                txnId,
                senderUpi.trim().toLowerCase(),
                receiverUpi.trim().toLowerCase(),
                amount,
                nonce,
                Instant.now()
        );

        MeshPacket packet = cryptoService.encryptInstruction(instruction, defaultTtl);

        if (relayNodes != null) {
            for (String node : relayNodes) {
                String cleanNode = node == null ? "" : node.trim();
                if (!cleanNode.isEmpty()) {
                    if (packet.getTtl() <= 0) {
                        break;
                    }
                    packet.setTtl(packet.getTtl() - 1);
                    packet.setHopCount(packet.getHopCount() + 1);
                    packet.getRoutePath().add(cleanNode);
                }
            }
        }
        return packet;
    }

    @Transactional
    public Transaction settlePacket(MeshPacket packet) {
        String packetHash = cryptoService.computePacketHash(packet);

        if (packet.getTtl() < 0) {
            Transaction expiredTxn = new Transaction(
                    "EXP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                    "unknown",
                    "unknown",
                    BigDecimal.ZERO,
                    "REJECTED",
                    "Packet TTL exhausted before reaching online gateway",
                    packetHash
            );
            return transactionRepository.save(expiredTxn);
        }

        PaymentInstruction instruction = cryptoService.decryptPacket(packet);

        Optional<Transaction> existing = transactionRepository.findByTxnId(instruction.getTxnId());
        if (existing.isPresent()) {
            Transaction dupTxn = new Transaction(
                    instruction.getTxnId() + "-DUP-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase(),
                    instruction.getSenderUpi(),
                    instruction.getReceiverUpi(),
                    instruction.getAmount(),
                    "DUPLICATE",
                    "Duplicate transaction ID ignored (replay protection)",
                    packetHash
            );
            return transactionRepository.save(dupTxn);
        }

        if (instruction.getAmount() == null || instruction.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return transactionRepository.save(new Transaction(
                    instruction.getTxnId(),
                    instruction.getSenderUpi(),
                    instruction.getReceiverUpi(),
                    instruction.getAmount() == null ? BigDecimal.ZERO : instruction.getAmount(),
                    "REJECTED",
                    "Amount must be greater than zero",
                    packetHash
            ));
        }

        if (instruction.getSenderUpi().equals(instruction.getReceiverUpi())) {
            return transactionRepository.save(new Transaction(
                    instruction.getTxnId(),
                    instruction.getSenderUpi(),
                    instruction.getReceiverUpi(),
                    instruction.getAmount(),
                    "REJECTED",
                    "Sender and receiver UPI IDs cannot be identical",
                    packetHash
            ));
        }

        Optional<Account> senderOpt = accountRepository.findByUpiId(instruction.getSenderUpi());
        Optional<Account> receiverOpt = accountRepository.findByUpiId(instruction.getReceiverUpi());

        if (senderOpt.isEmpty() || receiverOpt.isEmpty()) {
            return transactionRepository.save(new Transaction(
                    instruction.getTxnId(),
                    instruction.getSenderUpi(),
                    instruction.getReceiverUpi(),
                    instruction.getAmount(),
                    "REJECTED",
                    "Sender or receiver UPI account not found",
                    packetHash
            ));
        }

        Account sender = senderOpt.get();
        Account receiver = receiverOpt.get();

        if (sender.getBalance().compareTo(instruction.getAmount()) < 0) {
            return transactionRepository.save(new Transaction(
                    instruction.getTxnId(),
                    instruction.getSenderUpi(),
                    instruction.getReceiverUpi(),
                    instruction.getAmount(),
                    "REJECTED",
                    "Insufficient sender balance",
                    packetHash
            ));
        }

        sender.setBalance(sender.getBalance().subtract(instruction.getAmount()));
        receiver.setBalance(receiver.getBalance().add(instruction.getAmount()));
        accountRepository.save(sender);
        accountRepository.save(receiver);

        return transactionRepository.save(new Transaction(
                instruction.getTxnId(),
                instruction.getSenderUpi(),
                instruction.getReceiverUpi(),
                instruction.getAmount(),
                "SETTLED",
                "Settled via offline mesh (" + packet.getHopCount() + " hops)",
                packetHash
        ));
    }
}