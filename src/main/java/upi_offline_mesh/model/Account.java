package upi_offline_mesh.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String upiId;

    @Column(nullable = false)
    private String holderName;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Version
    private Long version;

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    public Account() {}

    public Account(String upiId, String holderName, BigDecimal balance) {
        this.upiId = upiId;
        this.holderName = holderName;
        this.balance = balance;
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }
    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
        this.updatedAt = Instant.now();
    }
    public Long getVersion() { return version; }
    public Instant getUpdatedAt() { return updatedAt; }
}