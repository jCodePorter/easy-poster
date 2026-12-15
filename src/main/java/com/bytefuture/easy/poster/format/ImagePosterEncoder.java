package com.bytefuture.easy.poster.format;

import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.options.PosterOptions;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.OutputStream;

/**
 * 图片输出编码器，支持 PNG、JPG、JPEG
 *
 * @author biaoy
 * @since 0.3.0
 */
public class ImagePosterEncoder implements PosterEncoder {

    /**
     * 当前编码器支持的图片格式
     */
    private final OutputFormat format;

    /**
     * 构造图片输出编码器
     *
     * @param format 图片格式，仅支持 PNG、JPG、JPEG
     */
    public ImagePosterEncoder(OutputFormat format) {
        if (format == null || format == OutputFormat.PDF) {
            throw new PosterException("image encoder requires png/jpg/jpeg format");
        }
        this.format = format;
    }

    @Override
    public OutputFormat format() {
        return format;
    }

    @Override
    public void encode(BufferedImage image, PosterOptions options, OutputStream out) throws Exception {
        if (image == null) {
            throw new PosterException("poster image can not be null");
        }
        BufferedImage output = format.isJpeg() ? flattenAlpha(image) : image;
        if (!ImageIO.write(output, format.name(), out)) {
            throw new PosterException("no image writer found for format: " + format.name());
        }
    }

    /**
     * JPG 不支持透明通道，将透明部分铺白后转为 RGB
     *
     * @param image 原始图片
     * @return 去除透明通道后的图片
     */
    private BufferedImage flattenAlpha(BufferedImage image) {
        if (image.getType() == BufferedImage.TYPE_INT_RGB) {
            return image;
        }
        BufferedImage rgbImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgbImage.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, image.getWidth(), image.getHeight());
            g.drawImage(image, 0, 0, null);
        } finally {
            g.dispose();
        }
        return rgbImage;
    }
}
