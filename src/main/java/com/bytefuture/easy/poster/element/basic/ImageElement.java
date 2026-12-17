package com.bytefuture.easy.poster.element.basic;

import com.bytefuture.easy.poster.element.AbstractDimensionElement;
import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.Dimension;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.image.ImageFilterProcessor;
import com.bytefuture.easy.poster.image.ImageFitter;
import com.bytefuture.easy.poster.image.ImageLoader;
import com.bytefuture.easy.poster.model.ClipShape;
import com.bytefuture.easy.poster.model.CornerRadius;
import com.bytefuture.easy.poster.model.Gradient;
import com.bytefuture.easy.poster.model.ImageFilter;
import com.bytefuture.easy.poster.model.PosterContext;
import com.bytefuture.easy.poster.model.Scale;
import com.bytefuture.easy.poster.options.Fit;
import com.bytefuture.easy.poster.utils.ImageUtils;
import lombok.AccessLevel;
import lombok.Getter;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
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

    /**
     * 图片适配方式，默认拉伸填满
     */
    private Fit fit = Fit.FILL;

    /**
     * 四角独立圆角半径
     */
    private CornerRadius cornerRadius;

    /**
     * 图片滤镜参数
     */
    private ImageFilter filter;

    /**
     * 是否调用过旧圆角预渲染
     */
    private boolean legacyRoundCornerApplied;

    /**
     * 渲染结果缓存
     */
    @Getter(AccessLevel.NONE)
    private transient RenderCache renderCache;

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
        this.image = ImageLoader.loadUrl(httpUrl);
        this.source = httpUrl;
        handleDimension();
    }

    public ImageElement(File file) {
        this.image = ImageLoader.loadFile(file);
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
     * 设置目标宽高，不重新采样源图
     *
     * @param width  目标宽度
     * @param height 目标高度
     * @return 当前图片元素
     */
    public ImageElement setSize(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new PosterException("image size must be positive");
        }
        this.width = width;
        this.height = height;
        invalidateRenderCache();
        return this;
    }

    /**
     * 设置图片适配方式
     *
     * @param fit 适配方式，不能为 null
     * @return 当前图片元素
     */
    public ImageElement setFit(Fit fit) {
        if (fit == null) {
            throw new PosterException("image fit can not be null");
        }
        this.fit = fit;
        invalidateRenderCache();
        return this;
    }

    /**
     * 设置四角独立圆角，传入 null 可清除圆角
     *
     * @param cornerRadius 四角圆角半径
     * @return 当前图片元素
     */
    public ImageElement setCornerRadius(CornerRadius cornerRadius) {
        validateCornerRadius(cornerRadius);
        this.cornerRadius = cornerRadius;
        return this;
    }

    /**
     * 设置四角统一圆角
     *
     * @param radius 圆角半径，不能为负数
     * @return 当前图片元素
     */
    public ImageElement setCornerRadius(int radius) {
        if (radius < 0) {
            throw new PosterException("image corner radius must not be negative");
        }
        this.cornerRadius = CornerRadius.of(radius);
        return this;
    }

    /**
     * 设置图片滤镜，传入 null 可清除滤镜
     *
     * @param filter 滤镜参数
     * @return 当前图片元素
     */
    public ImageElement setFilter(ImageFilter filter) {
        this.filter = filter;
        invalidateRenderCache();
        return this;
    }

    private static void validateCornerRadius(CornerRadius cornerRadius) {
        if (cornerRadius == null) {
            return;
        }
        if (cornerRadius.getTopLeft() < 0 || cornerRadius.getTopRight() < 0
                || cornerRadius.getBottomRight() < 0 || cornerRadius.getBottomLeft() < 0) {
            throw new PosterException("image corner radius must not be negative");
        }
    }

    private void invalidateRenderCache() {
        this.renderCache = null;
    }

    /**
     * 缩放
     *
     * @param scale 缩放参数
     */
    public ImageElement scale(Scale scale) {
        this.image = ImageUtils.scale(image, scale);
        handleDimension();
        invalidateRenderCache();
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
        invalidateRenderCache();
        return this;
    }

    /**
     * 圆角
     *
     * @param roundCorner 圆角宽度
     */
    public ImageElement roundCorner(final int roundCorner) {
        this.image = ImageUtils.roundedCorner(image, roundCorner);
        this.legacyRoundCornerApplied = true;
        handleDimension();
        invalidateRenderCache();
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
        boolean legacy = (fit == null || fit == Fit.FILL)
                && cornerRadius == null
                && (filter == null || filter.isNoop());
        if (legacy) {
            return doRenderLegacy(context, dimension, posterWidth, posterHeight);
        }
        return doRenderEnhanced(context, dimension, posterWidth, posterHeight);
    }

    private Point doRenderLegacy(PosterContext context, Dimension dimension, int posterWidth, int posterHeight) {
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

    private Point doRenderEnhanced(PosterContext context, Dimension dimension, int posterWidth, int posterHeight) {
        Point point = dimension.getPoint();
        Graphics2D g = context.getGraphics();
        int w = dimension.getWidth();
        int h = dimension.getHeight();

        Shape shape = buildRenderShape(point, w, h);
        applyShadow(context, shape != null ? shape : new java.awt.Rectangle(point.getX(), point.getY(), w, h));

        AffineTransform original = beginRotate(context, dimension);
        Shape savedClip = g.getClip();
        if (shape != null) {
            g.setClip(shape);
        }
        try {
            BufferedImage rendered = resolveRenderImage(w, h);
            g.drawImage(rendered, point.getX(), point.getY(), null);
            if (overlayGradient != null) {
                g.setPaint(overlayGradient.toGradient(dimension));
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
                g.fillRect(point.getX(), point.getY(), w, h);
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            }
        } finally {
            g.setClip(savedClip);
        }

        if (borderSize > 0) {
            Shape borderShape = shape != null ? shape
                    : new java.awt.Rectangle(point.getX(), point.getY(), w, h);
            g.setColor(borderColor != null ? borderColor : this.color);
            g.setStroke(new BasicStroke((float) borderSize));
            g.draw(borderShape);
        }

        endRotate(context, original);
        return point;
    }

    private BufferedImage resolveRenderImage(int w, int h) {
        Fit targetFit = fit == null ? Fit.FILL : fit;
        StringBuilder keyBuilder = new StringBuilder();
        keyBuilder.append(w).append('x').append(h).append('|').append(targetFit.name());
        if (filter != null) {
            keyBuilder.append('|').append(filter.getBlurRadius())
                    .append('|').append(filter.isGrayscale())
                    .append('|').append(filter.getBrightness())
                    .append('|').append(filter.getContrast());
        }
        String key = keyBuilder.toString();
        RenderCache cache = this.renderCache;
        if (cache != null && cache.source == image && key.equals(cache.key)) {
            return cache.rendered;
        }
        BufferedImage rendered = ImageFitter.render(image, w, h, targetFit);
        if (filter != null && !filter.isNoop()) {
            rendered = ImageFilterProcessor.apply(rendered, filter);
        }
        RenderCache next = new RenderCache();
        next.source = image;
        next.key = key;
        next.rendered = rendered;
        this.renderCache = next;
        return rendered;
    }

    private Shape buildRenderShape(Point point, int w, int h) {
        if (clipShape == ClipShape.CIRCLE) {
            return buildClipShape(point, w, h);
        }
        if (cornerRadius != null) {
            return buildCornerRadiusShape(point, w, h);
        }
        if (clipShape == ClipShape.ROUNDED_RECT) {
            return buildClipShape(point, w, h);
        }
        return null;
    }

    private Shape buildCornerRadiusShape(Point point, int w, int h) {
        double left = point.getX();
        double top = point.getY();
        double right = left + w;
        double bottom = top + h;
        int maxRadius = Math.max(0, Math.min(w, h) / 2);
        double topLeft = Math.min(cornerRadius.getTopLeft(), maxRadius);
        double topRight = Math.min(cornerRadius.getTopRight(), maxRadius);
        double bottomRight = Math.min(cornerRadius.getBottomRight(), maxRadius);
        double bottomLeft = Math.min(cornerRadius.getBottomLeft(), maxRadius);
        Path2D.Double path = new Path2D.Double();
        path.moveTo(left + topLeft, top);
        path.lineTo(right - topRight, top);
        path.quadTo(right, top, right, top + topRight);
        path.lineTo(right, bottom - bottomRight);
        path.quadTo(right, bottom, right - bottomRight, bottom);
        path.lineTo(left + bottomLeft, bottom);
        path.quadTo(left, bottom, left, bottom - bottomLeft);
        path.lineTo(left, top + topLeft);
        path.quadTo(left, top, left + topLeft, top);
        path.closePath();
        return path;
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

    private static final class RenderCache {

        private BufferedImage source;

        private String key;

        private BufferedImage rendered;
    }
}