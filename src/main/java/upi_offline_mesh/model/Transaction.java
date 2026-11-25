package upi_offline_mesh.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String txnId;

    @Column(nullable = false)
    private String senderUpi;

    @Column(nullable = false)
    private String receiverUpi;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private String status; // SETTLED, REJECTED, DUPLICATE

    private String reason;

    private String packetHash;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Transaction() {}

    public Transaction(String txnId, String senderUpi, String receiverUpi, BigDecimal amount,
                       String status, String reason, String packetHash) {
        this.txnId = txnId;
        this.senderUpi = senderUpi;
        this.receiverUpi = receiverUpi;
        this.amount = amount;
        this.status = status;
        this.reason = reason;
        this.packetHash = packetHash;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getTxnId() { return txnId; }
    public String getSenderUpi() { return senderUpi; }
    public String getReceiverUpi() { return receiverUpi; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getReason() { return reason; }
    public String getPacketHash() { return packetHash; }
    public Instant getCreatedAt() { return createdAt; }
}