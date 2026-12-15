package com.bytefuture.easy.poster.element.basic;

import com.bytefuture.easy.poster.element.AbstractDimensionElement;
import com.bytefuture.easy.poster.geometry.Dimension;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.LineStyle;
import com.bytefuture.easy.poster.model.PosterContext;
import lombok.Getter;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.util.Optional;

/**
 * 圆形
 *
 * @author biaoy
 * @since 2025/03/17
 */
@Getter
public class CircleElement extends AbstractDimensionElement<CircleElement> {

    /**
     * 线宽
     */
    private double borderSize = 0;

    /**
     * 边框颜色
     */
    private Color borderColor;

    /**
     * 边框样式
     */
    private LineStyle borderStyle;

    /**
     * 圆形构造器
     *
     * @param radius 半径
     */
    public CircleElement(final int radius) {
        this.width = radius * 2;
        this.height = radius * 2;
    }

    /**
     * 圆形构造器，当 width != height 时，绘制的是椭圆
     *
     * @param width  宽度
     * @param height 高度
     */
    public CircleElement(final int width, final int height) {
        this.width = width;
        this.height = height;
    }

    public CircleElement setBorderSize(final int borderSize) {
        this.borderSize = borderSize;
        return this;
    }

    public CircleElement setColor(final Color color) {
        this.color = color;
        return this;
    }

    public CircleElement setBorderColor(final Color color) {
        this.borderColor = color;
        return this;
    }

    public CircleElement setBorderColor(final String color) {
        this.borderColor = com.bytefuture.easy.tool.support.ColorUtils.hexToColor(color);
        return this;
    }

    public CircleElement setBorderStyle(final LineStyle style) {
        this.borderStyle = style;
        return this;
    }

    @Override
    public Point doRender(PosterContext context, Dimension dimension, int posterWidth, int posterHeight) {
        super.gradient(context, dimension);
        Point point = dimension.getPoint();
        Graphics2D g = context.getGraphics();

        int w = dimension.getWidth();
        int h = dimension.getHeight();
        Ellipse2D ellipse = new Ellipse2D.Double(point.getX(), point.getY(), w, h);

        applyShadow(context, ellipse);

        AffineTransform original = beginRotate(context, dimension);

        if (borderSize > 0 && borderColor != null) {
            Ellipse2D inner = new Ellipse2D.Double(
                    point.getX() + borderSize,
                    point.getY() + borderSize,
                    w - 2 * borderSize,
                    h - 2 * borderSize
            );
            g.fill(inner);
            Color borderC = borderColor != null ? borderColor : this.color;
            g.setColor(borderC);
            Stroke savedStroke = g.getStroke();
            if (borderStyle != null) {
                g.setStroke(borderStyle.toStroke((int) borderSize));
            } else {
                g.setStroke(new BasicStroke((float) borderSize));
            }
            g.draw(ellipse);
            g.setStroke(savedStroke);
        } else if (borderSize > 0) {
            Ellipse2D outer = new Ellipse2D.Double(point.getX(), point.getY(), w, h);
            Ellipse2D inner = new Ellipse2D.Double(
                    point.getX() + borderSize,
                    point.getY() + borderSize,
                    w - 2 * borderSize,
                    h - 2 * borderSize
            );
            java.awt.geom.Area ring = new java.awt.geom.Area(outer);
            ring.subtract(new java.awt.geom.Area(inner));
            g.fill(ring);
        } else {
            g.fill(ellipse);
        }

        endRotate(context, original);
        return dimension.getPoint();
    }

    @Override
    public void beforeRender(PosterContext context) {
        super.beforeRender(context);
        context.getGraphics().setColor(Optional.ofNullable(this.color).orElse(context.getConfig().getColor()));
    }
}