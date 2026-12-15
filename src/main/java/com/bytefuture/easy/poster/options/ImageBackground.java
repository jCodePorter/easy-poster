package com.bytefuture.easy.poster.options;

import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.utils.ImageUtils;
import lombok.Getter;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;

/**
 * 图片背景
 *
 * @author biaoy
 * @since 2026/12/13
 */
public class ImageBackground implements Background {

    /**
     * 图片地址，支持 http(s)、classpath 前缀和本地文件路径
     * 获取图片地址
     */
    @Getter
    private final String src;

    /**
     * 适配方式
     */
    @Getter
    private final Fit fit;

    /**
     * 已加载的图片缓存
     */
    private volatile BufferedImage image;

    /**
     * 使用图片地址和适配方式创建背景
     *
     * @param src 图片地址
     * @param fit 适配方式
     */
    public ImageBackground(String src, Fit fit) {
        if (src == null || src.trim().isEmpty()) {
            throw new PosterException("background image src can not be empty");
        }
        this.src = src.trim();
        this.fit = fit == null ? Fit.COVER : fit;
    }

    @Override
    public void paint(Graphics2D graphics, int width, int height) throws Exception {
        BufferedImage source = resolveImage();
        int sourceWidth = source.getWidth();
        int sourceHeight = source.getHeight();

        if (fit == Fit.FILL) {
            graphics.drawImage(source, 0, 0, width, height, null);
            return;
        }

        if (fit == Fit.TILE) {
            for (int y = 0; y < height; y += sourceHeight) {
                for (int x = 0; x < width; x += sourceWidth) {
                    graphics.drawImage(source, x, y, null);
                }
            }
            return;
        }

        double scale = fit == Fit.COVER
                ? Math.max(width / (double) sourceWidth, height / (double) sourceHeight)
                : Math.min(width / (double) sourceWidth, height / (double) sourceHeight);
        int drawWidth = (int) Math.round(sourceWidth * scale);
        int drawHeight = (int) Math.round(sourceHeight * scale);
        int drawX = (width - drawWidth) / 2;
        int drawY = (height - drawHeight) / 2;

        if (fit == Fit.CONTAIN) {
            // 等比完整显示时，不足部分留白
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, width, height);
        }
        graphics.drawImage(source, drawX, drawY, drawWidth, drawHeight, null);
    }

    private BufferedImage resolveImage() throws Exception {
        BufferedImage result = image;
        if (result == null) {
            synchronized (this) {
                result = image;
                if (result == null) {
                    result = loadImage();
                    image = result;
                }
            }
        }
        return result;
    }

    private BufferedImage loadImage() throws Exception {
        if (src.startsWith("http://") || src.startsWith("https://")) {
            return ImageUtils.loadUrl(src);
        }
        if (src.startsWith("classpath:")) {
            String path = src.substring("classpath:".length());
            if (path.startsWith("/")) {
                path = path.substring(1);
            }
            try (InputStream inputStream = ImageBackground.class.getClassLoader().getResourceAsStream(path)) {
                if (inputStream == null) {
                    throw new PosterException("classpath background image not found: " + path);
                }
                BufferedImage loaded = ImageIO.read(inputStream);
                if (loaded == null) {
                    throw new PosterException("unsupported background image content: " + src);
                }
                return loaded;
            }
        }
        return ImageUtils.loadFile(new File(src));
    }

}
