package com.campusconnect.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

@Service
public class QrCodeService {

    private final byte[] hmacSecret;

    public QrCodeService(@Value("${campusconnect.qr.hmac-secret}") String hmacSecret) {
        this.hmacSecret = hmacSecret.getBytes(StandardCharsets.UTF_8);
    }

    public String generateRegistrationCode(Long eventId) {
        String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return String.format("CC-E%d-%s", eventId, randomPart);
    }

    public String generateSignedQrToken(String registrationCode) {
        String signature = computeHmac(registrationCode);
        return "CC1:" + registrationCode + ":" + signature;
    }

    public boolean isValidSignedTokenFormat(String qrPayload) {
        if (qrPayload == null || !qrPayload.startsWith("CC1:")) {
            return false;
        }
        String[] parts = qrPayload.split(":");
        if (parts.length != 3) {
            return false;
        }
        String expected = computeHmac(parts[1]);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                parts[2].getBytes(StandardCharsets.UTF_8));
    }

    public String extractRegistrationCodeFromSignedToken(String qrPayload) {
        if (!isValidSignedTokenFormat(qrPayload)) {
            return null;
        }
        return qrPayload.split(":")[1];
    }

    public byte[] generateQrPng(String content, int size) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            Map<EncodeHintType, Object> hints = Map.of(
                    EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M,
                    EncodeHintType.MARGIN, 2
            );
            BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        } catch (WriterException | IOException ex) {
            throw new IllegalStateException("Failed to generate QR code image", ex);
        }
    }

    public String generateQrBase64DataUri(String content) {
        byte[] png = generateQrPng(content, 280);
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(png);
    }

    private String computeHmac(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(hmacSecret, "HmacSHA256"));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(raw).substring(0, 24).toUpperCase();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to sign QR token", ex);
        }
    }
}
