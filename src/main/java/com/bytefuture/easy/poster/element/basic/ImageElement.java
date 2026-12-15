package com.bytefuture.easy.poster.element.basic;

import com.bytefuture.easy.poster.element.AbstractDimensionElement;
import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.geometry.Dimension;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.ClipShape;
import com.bytefuture.easy.poster.model.Gradient;
import com.bytefuture.easy.poster.model.PosterContext;
import com.bytefuture.easy.poster.model.Scale;
import com.bytefuture.easy.poster.utils.ImageUtils;
import lombok.Getter;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 图片元素
 *
 * @author biaoy
 * @since 2025/02/20
 */
@Getter
public class ImageElement extends AbstractDimensionElement<ImageElement> implements IElement {
    /**
     * 输入的图片对象
     */
    private BufferedImage image;

    /**
     * 图片来源，由地址或文件构造时记录，供模板导出使用
     */
    private String source;

    /**
     * 裁剪形状
     */
    private ClipShape clipShape;

    /**
     * 裁剪圆角半径
     */
    private int clipRadius;

    /**
     * 边框线宽
     */
    private double borderSize = 0;

    /**
     * 边框颜色
     */
    private Color borderColor;

    /**
     * 渐变蒙层
     */
    private Gradient overlayGradient;

    public ImageElement(BufferedImage image) {
        this.image = image;
    }

    public ImageElement(BufferedImage image, int width, int height) {
        this.image = image;
        this.width = width;
        this.height = height;
    }

    /**
     * @param httpUrl 图片url
     */
    public ImageElement(String httpUrl) {
        this.image = ImageUtils.loadUrl(httpUrl);
        this.source = httpUrl;
        handleDimension();
    }

    public ImageElement(File file) {
        this.image = ImageUtils.loadFile(file);
        this.source = file.getPath();
        handleDimension();
    }

    /**
     * 设置图片来源
     *
     * @param source 图片地址
     * @return 当前图片元素
     */
    public ImageElement setSource(String source) {
        this.source = source;
        return this;
    }

    private void handleDimension() {
        this.width = image.getWidth();
        this.height = image.getHeight();
    }

    /**
     * 缩放
     *
     * @param scale 缩放参数
     */
    public ImageElement scale(Scale scale) {
        this.image = ImageUtils.scale(image, scale);
        handleDimension();
        return this;
    }

    /**
     * 旋转
     *
     * @param angel 角度
     */
    public ImageElement rotate(int angel) {
        this.setRotate(angel);
        return this;
    }

    /**
     * 裁剪
     *
     * @param ratio 裁剪比例，如"1:1", "4:3"
     */
    public ImageElement crop(String ratio) {
        this.image = ImageUtils.crop(image, ratio);
        handleDimension();
        return this;
    }

    /**
     * 圆角
     *
     * @param roundCorner 圆角宽度
     */
    public ImageElement roundCorner(final int roundCorner) {
        this.image = ImageUtils.roundedCorner(image, roundCorner);
        handleDimension();
        return this;
    }

    /**
     * 裁剪为圆形
     */
    public ImageElement setClipCircle() {
        this.clipShape = ClipShape.CIRCLE;
        return this;
    }

    /**
     * 裁剪为圆角矩形
     *
     * @param radius 圆角半径
     */
    public ImageElement setClipRoundedRect(int radius) {
        this.clipShape = ClipShape.ROUNDED_RECT;
        this.clipRadius = radius;
        return this;
    }

    public ImageElement setBorderSize(final int borderSize) {
        this.borderSize = borderSize;
        return this;
    }

    public ImageElement setBorderColor(final Color color) {
        this.borderColor = color;
        return this;
    }

    public ImageElement setBorderColor(final String color) {
        this.borderColor = com.bytefuture.easy.tool.support.ColorUtils.hexToColor(color);
        return this;
    }

    public ImageElement setOverlayGradient(final Gradient gradient) {
        this.overlayGradient = gradient;
        return this;
    }

    @Override
    public Point doRender(PosterContext context, Dimension dimension, int posterWidth, int posterHeight) {
        Point point = dimension.getPoint();
        Graphics2D g = context.getGraphics();
        int w = dimension.getWidth();
        int h = dimension.getHeight();

        Shape clip = buildClipShape(point, w, h);
        applyShadow(context, clip != null ? clip : new java.awt.Rectangle(point.getX(), point.getY(), w, h));

        AffineTransform original = beginRotate(context, dimension);

        Shape savedClip = g.getClip();
        if (clip != null) {
            g.setClip(clip);
        }

        g.drawImage(this.getImage(), point.getX(), point.getY(), w, h, null);

        if (overlayGradient != null) {
            g.setPaint(overlayGradient.toGradient(dimension));
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            g.fillRect(point.getX(), point.getY(), w, h);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }

        g.setClip(savedClip);

        if (borderSize > 0) {
            Shape borderShape = clip != null ? clip
                    : new java.awt.Rectangle(point.getX(), point.getY(), w, h);
            g.setColor(borderColor != null ? borderColor : this.color);
            g.setStroke(new BasicStroke((float) borderSize));
            g.draw(borderShape);
        }

        endRotate(context, original);
        return point;
    }

    private Shape buildClipShape(Point point, int w, int h) {
        if (clipShape == ClipShape.CIRCLE) {
            double r = Math.min(w, h) / 2.0;
            double cx = point.getX() + (w - r * 2) / 2.0;
            double cy = point.getY() + (h - r * 2) / 2.0;
            return new Ellipse2D.Double(cx, cy, r * 2, r * 2);
        }
        if (clipShape == ClipShape.ROUNDED_RECT) {
            return new RoundRectangle2D.Double(point.getX(), point.getY(), w, h, clipRadius, clipRadius);
        }
        return null;
    }
}