package upi_offline_mesh.model;

import java.math.BigDecimal;
import java.time.Instant;

public class PaymentInstruction {

    private String txnId;
    private String senderUpi;
    private String receiverUpi;
    private BigDecimal amount;
    private String nonce;
    private Instant signedAt;

    public PaymentInstruction() {}

    public PaymentInstruction(String txnId, String senderUpi, String receiverUpi,
                              BigDecimal amount, String nonce, Instant signedAt) {
        this.txnId = txnId;
        this.senderUpi = senderUpi;
        this.receiverUpi = receiverUpi;
        this.amount = amount;
        this.nonce = nonce;
        this.signedAt = signedAt;
    }

    public String getTxnId() { return txnId; }
    public void setTxnId(String txnId) { this.txnId = txnId; }
    public String getSenderUpi() { return senderUpi; }
    public void setSenderUpi(String senderUpi) { this.senderUpi = senderUpi; }
    public String getReceiverUpi() { return receiverUpi; }
    public void setReceiverUpi(String receiverUpi) { this.receiverUpi = receiverUpi; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getNonce() { return nonce; }
    public void setNonce(String nonce) { this.nonce = nonce; }
    public Instant getSignedAt() { return signedAt; }
    public void setSignedAt(Instant signedAt) { this.signedAt = signedAt; }
}