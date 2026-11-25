package upi_offline_mesh.service;

import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;
import upi_offline_mesh.model.MeshPacket;
import upi_offline_mesh.model.PaymentInstruction;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

@Service
public class CryptoService {

    private static final int AES_KEY_BITS = 256;
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;

    private final KeyPair serverKeyPair;
    private final JsonMapper jsonMapper;

    public CryptoService(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
        this.serverKeyPair = generateRsaKeyPair();
    }

    private KeyPair generateRsaKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to initialize RSA key pair", e);
        }
    }

    public String getPublicKeyBase64() {
        return Base64.getEncoder().encodeToString(serverKeyPair.getPublic().getEncoded());
    }

    public MeshPacket encryptInstruction(PaymentInstruction instruction, int ttl) {
        try {
            String payloadJson = jsonMapper.writeValueAsString(instruction);

            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(AES_KEY_BITS);
            SecretKey aesKey = keyGen.generateKey();

            byte[] iv = new byte[GCM_IV_LENGTH];
            SecureRandom.getInstanceStrong().nextBytes(iv);

            Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
            aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
            byte[] ciphertext = aesCipher.doFinal(payloadJson.getBytes(StandardCharsets.UTF_8));

            Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            rsaCipher.init(Cipher.ENCRYPT_MODE, serverKeyPair.getPublic());
            byte[] encryptedAesKey = rsaCipher.doFinal(aesKey.getEncoded());

            MeshPacket packet = new MeshPacket();
            packet.setPacketId("PKT-" + instruction.getTxnId());
            packet.setEncryptedAesKeyBase64(Base64.getEncoder().encodeToString(encryptedAesKey));
            packet.setIvBase64(Base64.getEncoder().encodeToString(iv));
            packet.setCiphertextBase64(Base64.getEncoder().encodeToString(ciphertext));
            packet.setTtl(ttl);
            packet.setHopCount(0);
            packet.getRoutePath().add(instruction.getSenderUpi());
            return packet;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to encrypt payment instruction", e);
        }
    }

    public PaymentInstruction decryptPacket(MeshPacket packet) {
        try {
            byte[] encryptedAesKey = Base64.getDecoder().decode(packet.getEncryptedAesKeyBase64());
            byte[] iv = Base64.getDecoder().decode(packet.getIvBase64());
            byte[] ciphertext = Base64.getDecoder().decode(packet.getCiphertextBase64());

            Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            rsaCipher.init(Cipher.DECRYPT_MODE, serverKeyPair.getPrivate());
            byte[] rawAesKey = rsaCipher.doFinal(encryptedAesKey);
            SecretKey aesKey = new SecretKeySpec(rawAesKey, "AES");

            Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
            aesCipher.init(Cipher.DECRYPT_MODE, aesKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
            byte[] plainBytes = aesCipher.doFinal(ciphertext);

            String payloadJson = new String(plainBytes, StandardCharsets.UTF_8);
            return jsonMapper.readValue(payloadJson, PaymentInstruction.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid or tampered mesh packet", e);
        }
    }

    public String computePacketHash(MeshPacket packet) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String raw = packet.getPacketId() + "|" + packet.getIvBase64() + "|" + packet.getCiphertextBase64();
            byte[] hashBytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to compute SHA-256 hash", e);
        }
    }
}