package com.bytefuture.easy.poster.element.basic;

import com.bytefuture.easy.poster.element.AbstractElement;
import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.geometry.Dimension;
import com.bytefuture.easy.poster.model.*;
import lombok.Getter;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.util.List;
import java.util.Optional;

/**
 * 线段类型
 *
 * @author biaoy
 * @since 2025/03/21
 */
@Getter
public class LineElement extends AbstractElement<LineElement> implements IElement {

    /**
     * 起始坐标点
     */
    private final Point start;

    /**
     * 结束坐标点
     */
    private final Point end;

    /**
     * 多段线坐标点
     */
    private final List<Point> points;

    /**
     * 线宽
     */
    private int borderSize = 1;

    /**
     * 线段样式
     */
    private LineStyle lineStyle;

    /**
     * 箭头方向
     */
    private ArrowDirection arrowDirection;

    /**
     * 箭头大小
     */
    private int arrowSize = 10;

    /**
     * 端点样式
     */
    private LineCap lineCap;

    /**
     * 自定义虚线样式
     */
    private float[] dashPattern;

    public LineElement(Point start, Point end) {
        this.start = start;
        this.end = end;
        this.points = null;
    }

    public LineElement(Point start, Point end, int borderSize) {
        this.start = start;
        this.end = end;
        this.borderSize = borderSize;
        this.points = null;
    }

    public LineElement(List<Point> points) {
        this.start = points.get(0);
        this.end = points.get(points.size() - 1);
        this.points = points;
    }

    public LineElement setLineStyle(final LineStyle lineStyle) {
        this.lineStyle = lineStyle;
        return this;
    }

    public LineElement setBorderSize(final int borderSize) {
        this.borderSize = borderSize;
        return this;
    }

    public LineElement setArrow(final ArrowDirection direction) {
        this.arrowDirection = direction;
        return this;
    }

    public LineElement setArrowSize(final int size) {
        this.arrowSize = size;
        return this;
    }

    public LineElement setLineCap(final LineCap cap) {
        this.lineCap = cap;
        return this;
    }

    public LineElement setDashPattern(final float[] pattern) {
        this.dashPattern = pattern;
        return this;
    }

    @Override
    public Dimension calculateDimension(PosterContext context, int posterWidth, int posterHeight) {
        if (points != null) {
            int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
            int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
            for (Point p : points) {
                minX = Math.min(minX, p.getX());
                minY = Math.min(minY, p.getY());
                maxX = Math.max(maxX, p.getX());
                maxY = Math.max(maxY, p.getY());
            }
            return Dimension.builder()
                    .point(Point.of(minX, minY))
                    .width(maxX - minX)
                    .height(maxY - minY)
                    .build();
        }
        int minX = Math.min(this.start.getX(), this.end.getX());
        int minY = Math.min(this.start.getY(), this.end.getY());
        int width = Math.abs(this.end.getX() - this.start.getX());
        int height = Math.abs(this.end.getY() - this.start.getY());
        return Dimension.builder()
                .point(Point.of(minX, minY))
                .width(width)
                .height(height)
                .build();
    }

    @Override
    public Point doRender(PosterContext context, Dimension dimension, int posterWidth, int posterHeight) {
        Graphics2D g = context.getGraphics();

        if (this.gradient != null) {
            g.setPaint(this.gradient.toGradient(dimension));
        }

        AffineTransform original = beginRotate(context, dimension);

        if (points != null) {
            drawPolyline(g);
            if (arrowDirection != null) {
                drawPolylineArrow(g);
            }
        } else {
            g.drawLine(this.start.getX(), start.getY(), this.end.getX(), this.end.getY());
            if (arrowDirection != null) {
                drawArrow(g);
            }
        }

        endRotate(context, original);
        return this.start;
    }

    private void drawPolyline(Graphics2D g) {
        Path2D path = new Path2D.Double();
        path.moveTo(points.get(0).getX(), points.get(0).getY());
        for (int i = 1; i < points.size(); i++) {
            path.lineTo(points.get(i).getX(), points.get(i).getY());
        }
        g.draw(path);
    }

    private void drawPolylineArrow(Graphics2D g) {
        int size = points.size();
        if (arrowDirection == ArrowDirection.START || arrowDirection == ArrowDirection.BOTH) {
            drawArrowHead(g, points.get(1), points.get(0));
        }
        if (arrowDirection == ArrowDirection.END || arrowDirection == ArrowDirection.BOTH) {
            drawArrowHead(g, points.get(size - 2), points.get(size - 1));
        }
    }

    private void drawArrow(Graphics2D g) {
        if (arrowDirection == ArrowDirection.START || arrowDirection == ArrowDirection.BOTH) {
            drawArrowHead(g, end, start);
        }
        if (arrowDirection == ArrowDirection.END || arrowDirection == ArrowDirection.BOTH) {
            drawArrowHead(g, start, end);
        }
    }

    private void drawArrowHead(Graphics2D g, Point from, Point to) {
        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len == 0) {
            return;
        }
        double ux = dx / len;
        double uy = dy / len;
        double px = -uy;
        double py = ux;

        int x1 = to.getX() - (int) (ux * arrowSize);
        int y1 = to.getY() - (int) (uy * arrowSize);
        int x2 = x1 + (int) (px * arrowSize / 2);
        int y2 = y1 + (int) (py * arrowSize / 2);
        int x3 = x1 - (int) (px * arrowSize / 2);
        int y3 = y1 - (int) (py * arrowSize / 2);

        Color savedColor = g.getColor();
        if (this.gradient == null) {
            g.setColor(Optional.ofNullable(this.color).orElse(Color.BLACK));
        }
        Polygon arrowHead = new Polygon(
                new int[]{to.getX(), x2, x3},
                new int[]{to.getY(), y2, y3},
                3
        );
        g.fill(arrowHead);
        if (this.gradient == null) {
            g.setColor(savedColor);
        }
    }

    @Override
    public void beforeRender(PosterContext context) {
        super.beforeRender(context);
        Graphics2D g = context.getGraphics();
        g.setColor(Optional.ofNullable(this.color).orElse(context.getConfig().getColor()));
        int cap = lineCap != null ? lineCap.toAwtCap() : BasicStroke.CAP_BUTT;
        if (dashPattern != null) {
            g.setStroke(new BasicStroke(borderSize, cap, BasicStroke.JOIN_MITER, 10f, dashPattern, 0f));
        } else if (this.lineStyle != null) {
            g.setStroke(this.lineStyle.toStroke(this.borderSize, cap));
        } else {
            g.setStroke(new BasicStroke(this.borderSize, cap, BasicStroke.JOIN_MITER));
        }
    }
}