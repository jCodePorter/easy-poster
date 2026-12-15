package com.bytefuture.easy.poster.model;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import lombok.Getter;

/**
 * 阴影
 *
 * @author biaoy
 * @since 2026/06/02
 */
@Getter
public class Shadow {

    private final Color color;
    private final int offsetX;
    private final int offsetY;
    private final int blurRadius;

    private Shadow(Color color, int offsetX, int offsetY, int blurRadius) {
        this.color = color;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.blurRadius = blurRadius;
    }

    public static Shadow of(Color color, int offsetX, int offsetY, int blurRadius) {
        return new Shadow(color, offsetX, offsetY, blurRadius);
    }

    public static Shadow of(String colorHex, int offsetX, int offsetY, int blurRadius) {
        return new Shadow(com.bytefuture.easy.tool.support.ColorUtils.hexToColor(colorHex), offsetX, offsetY, blurRadius);
    }

    public void apply(Graphics2D g, Shape shape) {
        if (blurRadius <= 0) {
            g.setColor(color);
            AffineTransform saved = g.getTransform();
            g.translate(offsetX, offsetY);
            g.fill(shape);
            g.setTransform(saved);
            return;
        }
        java.awt.Rectangle bounds = shape.getBounds();
        int pad = blurRadius * 2;
        int width = bounds.width + pad;
        int height = bounds.height + pad;
        if (width <= 0 || height <= 0) {
            return;
        }
        BufferedImage shadowBuf = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D sg = shadowBuf.createGraphics();
        sg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        sg.translate(pad / 2.0 - bounds.x, pad / 2.0 - bounds.y);
        sg.setColor(color);
        sg.fill(shape);
        sg.dispose();

        float[] matrix = buildBlurMatrix(blurRadius);
        ConvolveOp op = new ConvolveOp(new Kernel(matrix.length, 1, matrix), ConvolveOp.EDGE_NO_OP, null);
        ConvolveOp op2 = new ConvolveOp(new Kernel(1, matrix.length, matrix), ConvolveOp.EDGE_NO_OP, null);
        BufferedImage blurred = op2.filter(op.filter(shadowBuf, null), null);

        g.drawImage(blurred, bounds.x + offsetX - pad / 2, bounds.y + offsetY - pad / 2, null);
    }

    private float[] buildBlurMatrix(int radius) {
        int size = radius * 2 + 1;
        float[] matrix = new float[size];
        float sigma = radius / 3.0f;
        float sum = 0;
        for (int i = 0; i < size; i++) {
            float x = i - radius;
            matrix[i] = (float) Math.exp(-(x * x) / (2 * sigma * sigma));
            sum += matrix[i];
        }
        for (int i = 0; i < size; i++) {
            matrix[i] /= sum;
        }
        return matrix;
    }
}