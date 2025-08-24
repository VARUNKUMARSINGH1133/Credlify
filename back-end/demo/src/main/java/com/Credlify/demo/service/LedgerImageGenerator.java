package com.Credlify.demo.service;

import com.Credlify.demo.model.AuditLog;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class LedgerImageGenerator {

    public static String generateImageForEntry(AuditLog log, String parentDirPath) throws Exception {
        int width = 400;
        int height = 220;
        BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = bufferedImage.createGraphics();

        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);

        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        int y = 30;
        g2d.drawString("Audit Log Receipt", 20, y);

        y += 30;
        g2d.setFont(new Font("Arial", Font.PLAIN, 14));
        g2d.drawString("Action: " + log.getAction(), 20, y);
        y += 25;
        g2d.drawString("Entity: " + log.getEntityName(), 20, y);
        y += 25;
        g2d.drawString("Entity ID: " + log.getEntityId(), 20, y);
        y += 25;
        g2d.drawString("Performed By: " + log.getPerformedBy(), 20, y);
        y += 25;
        g2d.drawString("Timestamp: " + log.getTimestamp(), 20, y);
        y += 25;
        g2d.drawString("Details: " + log.getDetails(), 20, y);

        g2d.dispose();

        String fileName = "audit_log_" + log.getEntityId() + "_" + System.currentTimeMillis() + ".png";
        File parentDir = new File(parentDirPath);
        if (!parentDir.exists()) parentDir.mkdirs();
        File imageFile = new File(parentDir, fileName);

        ImageIO.write(bufferedImage, "png", imageFile);

        return imageFile.getAbsolutePath();
    }


}
