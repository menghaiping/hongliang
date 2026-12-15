package com.yoao.plugin.system.service;

import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.system.vo.CaptchaResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

@Service
public class CaptchaService {

    private static final String CACHE_MODULE = "system-auth-captcha";
    private static final String CHARACTERS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final int LENGTH = 4;
    private static final int WIDTH = 132;
    private static final int HEIGHT = 48;
    private static final long TTL_SECONDS = 120;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final RedisCacheService cache;
    private final boolean enabled;

    public CaptchaService(RedisCacheService cache,
                          @Value("${app.auth.captcha-enabled:false}") boolean enabled) {
        this.cache = cache;
        this.enabled = enabled;
    }

    public CaptchaResponse create() {
        StringBuilder code = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            code.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }
        String image = renderImage(code.toString());
        String id = UUID.randomUUID().toString();
        cache.put(CACHE_MODULE, id, code.toString(), Duration.ofSeconds(TTL_SECONDS));
        return new CaptchaResponse(id, image, TTL_SECONDS);
    }

    public void verifyForLogin(String id, String code) {
        if (!enabled) {
            return;
        }
        if (!StringUtils.hasText(id) || !StringUtils.hasText(code)) {
            throw new BizException("error.plugin.system.captcha-required");
        }
        String cached = cache.get(CACHE_MODULE, id, String.class);
        // Only the request that deletes the challenge may use it, including concurrent attempts.
        if (cached == null || !cache.delete(CACHE_MODULE, id)) {
            throw new BizException("error.plugin.system.captcha-expired");
        }
        if (!cached.equalsIgnoreCase(code.trim())) {
            throw new BizException("error.plugin.system.captcha-invalid");
        }
    }

    private String renderImage(String code) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setColor(new Color(250, 244, 252));
            graphics.fillRect(0, 0, WIDTH, HEIGHT);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (int i = 0; i < 8; i++) {
                graphics.setColor(new Color(170 + RANDOM.nextInt(60), 150 + RANDOM.nextInt(60), 200));
                graphics.drawLine(RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT),
                    RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT));
            }
            graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
            for (int i = 0; i < code.length(); i++) {
                Graphics2D letter = (Graphics2D) graphics.create();
                try {
                    letter.setColor(new Color(65 + RANDOM.nextInt(65), 45 + RANDOM.nextInt(55), 105 + RANDOM.nextInt(65)));
                    letter.translate(12 + i * 29, 34 + RANDOM.nextInt(5));
                    letter.rotate((RANDOM.nextDouble() - 0.5) * 0.4);
                    letter.drawString(String.valueOf(code.charAt(i)), 0, 0);
                } finally {
                    letter.dispose();
                }
            }
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ImageIO.write(image, "png", output);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(output.toByteArray());
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to generate captcha image", ex);
        } finally {
            graphics.dispose();
        }
    }
}
