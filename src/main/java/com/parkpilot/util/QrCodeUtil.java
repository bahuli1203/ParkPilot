package com.parkpilot.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.io.File;
import java.nio.file.FileSystems;
import java.nio.file.Path;

@Component
public class QrCodeUtil {

    private static final Logger log = LoggerFactory.getLogger(QrCodeUtil.class);
    private static final String QR_CODE_DIR = "src/main/resources/static/qrcodes/";

    public String generateQrCode(String data, String fileName) {
        try {
            // Ensure directory exists
            File directory = new File(QR_CODE_DIR);
            if (!directory.exists()) {
                boolean created = directory.mkdirs();
                log.info("Creating QR Code directory at: {} (Result: {})", directory.getAbsolutePath(), created);
            }

            String fullPath = QR_CODE_DIR + fileName;
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, 250, 250);

            Path path = FileSystems.getDefault().getPath(fullPath);
            MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);
            log.info("Successfully generated QR Code at: {}", fullPath);

            return "qrcodes/" + fileName;
        } catch (Exception e) {
            log.error("Failed to generate QR Code: ", e);
            return null;
        }
    }
}
