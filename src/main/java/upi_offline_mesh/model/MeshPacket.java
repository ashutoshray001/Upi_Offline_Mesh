package upi_offline_mesh.model;

import java.util.ArrayList;
import java.util.List;

public class MeshPacket {

    private String packetId;
    private String encryptedAesKeyBase64;
    private String ivBase64;
    private String ciphertextBase64;
    private int ttl;
    private int hopCount;
    private List<String> routePath = new ArrayList<>();

    public MeshPacket() {}

    public String getPacketId() { return packetId; }
    public void setPacketId(String packetId) { this.packetId = packetId; }
    public String getEncryptedAesKeyBase64() { return encryptedAesKeyBase64; }
    public void setEncryptedAesKeyBase64(String encryptedAesKeyBase64) { this.encryptedAesKeyBase64 = encryptedAesKeyBase64; }
    public String getIvBase64() { return ivBase64; }
    public void setIvBase64(String ivBase64) { this.ivBase64 = ivBase64; }
    public String getCiphertextBase64() { return ciphertextBase64; }
    public void setCiphertextBase64(String ciphertextBase64) { this.ciphertextBase64 = ciphertextBase64; }
    public int getTtl() { return ttl; }
    public void setTtl(int ttl) { this.ttl = ttl; }
    public int getHopCount() { return hopCount; }
    public void setHopCount(int hopCount) { this.hopCount = hopCount; }
    public List<String> getRoutePath() { return routePath; }
    public void setRoutePath(List<String> routePath) { this.routePath = routePath; }
}