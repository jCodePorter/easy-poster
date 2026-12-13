package com.bytefuture.easy.poster.element.basic;

import com.bytefuture.easy.poster.element.AbstractDimensionElement;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.geometry.Dimension;
import com.bytefuture.easy.poster.model.CornerRadius;
import com.bytefuture.easy.poster.model.LineStyle;
import com.bytefuture.easy.poster.model.PosterContext;
import lombok.Getter;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Optional;

/**
 * 矩形元素
 *
 * @author biaoy
 * @since 2025/03/16
 */
@Getter
public class RectangleElement extends AbstractDimensionElement<RectangleElement> {

    /**
     * 线宽
     */
    private double borderSize = 0;

    /**
     * 圆角宽度
     */
    private double arcWidth = 0;

    /**
     * 圆角高度
     */
    private double arcHeight = 0;

    /**
     * 边框颜色
     */
    private Color borderColor;

    /**
     * 边框样式
     */
    private LineStyle borderStyle;

    /**
     * 四角独立圆角
     */
    private CornerRadius cornerRadius;

    public RectangleElement(final int width, final int height) {
        this.width = width;
        this.height = height;
    }

    public RectangleElement setArc(final int arc) {
        this.arcWidth = arc;
        this.arcHeight = arc;
        return this;
    }

    public RectangleElement setArc(final int arcWidth, final int arcHeight) {
        this.arcWidth = arcWidth;
        this.arcHeight = arcHeight;
        return this;
    }

    public RectangleElement setBorderSize(final int borderSize) {
        this.borderSize = borderSize;
        return this;
    }

    public RectangleElement setBorderColor(final Color color) {
        this.borderColor = color;
        return this;
    }

    public RectangleElement setBorderColor(final String color) {
        this.borderColor = com.bytefuture.easy.tool.support.ColorUtils.hexToColor(color);
        return this;
    }

    public RectangleElement setBorderStyle(final LineStyle style) {
        this.borderStyle = style;
        return this;
    }

    public RectangleElement setCornerRadius(final CornerRadius cr) {
        this.cornerRadius = cr;
        return this;
    }

    @Override
    public Point doRender(PosterContext context, Dimension dimension, int posterWidth, int posterHeight) {
        super.gradient(context, dimension);
        Point point = dimension.getPoint();
        Graphics2D g = context.getGraphics();

        int w = dimension.getWidth();
        int h = dimension.getHeight();

        Shape shape = buildShape(point, w, h);
        applyShadow(context, shape);

        AffineTransform original = beginRotate(context, dimension);

        if (borderSize > 0 && borderColor != null) {
            g.fill(shape);
            g.setColor(borderColor);
            Stroke savedStroke = g.getStroke();
            if (borderStyle != null) {
                g.setStroke(borderStyle.toStroke((int) borderSize));
            } else {
                g.setStroke(new BasicStroke((float) borderSize));
            }
            g.draw(shape);
            g.setStroke(savedStroke);
        } else if (borderSize > 0 && borderSize < Math.max(this.width, this.height)) {
            Shape inner = buildInnerShape(point, w, h);
            Area outerArea = new Area(shape);
            outerArea.subtract(new Area(inner));
            g.fill(outerArea);
        } else {
            g.fill(shape);
        }

        endRotate(context, original);
        return dimension.getPoint();
    }

    private Shape buildShape(Point point, int w, int h) {
        if (cornerRadius != null) {
            return buildCornerRadiusPath(point, w, h);
        }
        return new RoundRectangle2D.Double(point.getX(), point.getY(), w, h, this.arcWidth, this.arcHeight);
    }

    private Shape buildInnerShape(Point point, int w, int h) {
        if (cornerRadius != null) {
            return buildCornerRadiusPath(
                    Point.of(point.getX() + (int) borderSize, point.getY() + (int) borderSize),
                    w - 2 * (int) borderSize, h - 2 * (int) borderSize);
        }
        return new RoundRectangle2D.Double(
                point.getX() + borderSize,
                point.getY() + borderSize,
                w - 2 * borderSize,
                h - 2 * borderSize,
                Math.max(0, this.arcWidth - borderSize),
                Math.max(0, this.arcHeight - borderSize)
        );
    }

    private Shape buildCornerRadiusPath(Point point, int w, int h) {
        int x = point.getX();
        int y = point.getY();
        int tl = cornerRadius.getTopLeft();
        int tr = cornerRadius.getTopRight();
        int br = cornerRadius.getBottomRight();
        int bl = cornerRadius.getBottomLeft();

        Path2D path = new Path2D.Double();
        path.moveTo(x + tl, y);
        path.lineTo(x + w - tr, y);
        path.quadTo(x + w, y, x + w, y + tr);
        path.lineTo(x + w, y + h - br);
        path.quadTo(x + w, y + h, x + w - br, y + h);
        path.lineTo(x + bl, y + h);
        path.quadTo(x, y + h, x, y + h - bl);
        path.lineTo(x, y + tl);
        path.quadTo(x, y, x + tl, y);
        path.closePath();
        return path;
    }

    @Override
    public void beforeRender(PosterContext context) {
        super.beforeRender(context);
        context.getGraphics().setColor(Optional.ofNullable(this.color).orElse(context.getConfig().getColor()));
    }
}