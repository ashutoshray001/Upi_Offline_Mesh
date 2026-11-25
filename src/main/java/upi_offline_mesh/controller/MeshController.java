package upi_offline_mesh.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import upi_offline_mesh.model.MeshPacket;
import upi_offline_mesh.model.Transaction;
import upi_offline_mesh.repository.AccountRepository;
import upi_offline_mesh.repository.TransactionRepository;
import upi_offline_mesh.service.CryptoService;
import upi_offline_mesh.service.MeshSettlementService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class MeshController {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final MeshSettlementService settlementService;
    private final CryptoService cryptoService;

    private MeshPacket lastPacket;

    public MeshController(AccountRepository accountRepository,
                          TransactionRepository transactionRepository,
                          MeshSettlementService settlementService,
                          CryptoService cryptoService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.settlementService = settlementService;
        this.cryptoService = cryptoService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("accounts", accountRepository.findAll());
        model.addAttribute("transactions", transactionRepository.findTop50ByOrderByCreatedAtDesc());
        model.addAttribute("lastPacket", lastPacket);
        model.addAttribute("publicKey", cryptoService.getPublicKeyBase64());
        return "index";
    }

    @PostMapping("/packet/create")
    public String createPacket(@RequestParam String senderUpi,
                               @RequestParam String receiverUpi,
                               @RequestParam BigDecimal amount,
                               @RequestParam(defaultValue = "node-1, node-2") String relays,
                               RedirectAttributes redirectAttributes) {
        List<String> relayList = Arrays.stream(relays.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        this.lastPacket = settlementService.createAndHopPacket(senderUpi, receiverUpi, amount, relayList);
        redirectAttributes.addFlashAttribute("message",
                "Encrypted packet " + lastPacket.getPacketId() + " created (" + lastPacket.getHopCount() + " hops, TTL left: " + lastPacket.getTtl() + ").");
        return "redirect:/";
    }

    @PostMapping("/packet/settle")
    public String settlePacket(RedirectAttributes redirectAttributes) {
        if (lastPacket == null) {
            redirectAttributes.addFlashAttribute("error", "No active mesh packet to settle. Create one first.");
            return "redirect:/";
        }
        Transaction txn = settlementService.settlePacket(lastPacket);
        if ("SETTLED".equals(txn.getStatus())) {
            redirectAttributes.addFlashAttribute("message",
                    "Settled " + txn.getTxnId() + " for ₹" + txn.getAmount() + " (" + txn.getReason() + ").");
        } else {
            redirectAttributes.addFlashAttribute("error",
                    txn.getStatus() + " (" + txn.getTxnId() + "): " + txn.getReason());
        }
        return "redirect:/";
    }
}