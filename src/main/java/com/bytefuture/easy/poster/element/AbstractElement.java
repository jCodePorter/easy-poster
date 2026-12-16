package com.bytefuture.easy.poster.element;

import com.bytefuture.easy.poster.element.advance.ComposeElement;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.*;
import com.bytefuture.easy.poster.geometry.Dimension;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.layout.LayoutConstraints;
import com.bytefuture.easy.poster.layout.LayoutContext;
import com.bytefuture.easy.poster.model.Gradient;
import com.bytefuture.easy.poster.model.PosterContext;
import com.bytefuture.easy.poster.model.RelativeDirection;
import com.bytefuture.easy.poster.model.Shadow;
import com.bytefuture.easy.tool.support.ColorUtils;
import lombok.Getter;

import java.awt.*;
import java.awt.geom.AffineTransform;

/**
 * 视图抽象类，存储共有属性
 *
 * @author biaoy
 * @since 2025/02/20
 */
@Getter
public abstract class AbstractElement<T extends AbstractElement> implements IElement {
    /**
     * 透明度
     */
    protected float alpha = 1F;

    /**
     * 旋转角度
     */
    protected int rotate = 0;

    /**
     * 位置
     */
    protected Position position;

    /**
     * 渐变设置
     */
    protected Gradient gradient;

    /**
     * 阴影设置
     */
    protected Shadow shadow;

    /**
     * 颜色
     */
    protected Color color = Color.BLACK;

    /**
     * 元素标识
     */
    protected String id;

    /**
     * 绘制层级
     */
    protected int zIndex = 0;

    public T setColor(final Color color) {
        this.color = color;
        return (T) this;
    }

    /**
     * 设置文本颜色，十六进制模式
     *
     * @param color 颜色，比如 #FF0000
     */
    public T setColor(String color) {
        this.color = ColorUtils.hexToColor(color);
        return (T) this;
    }

    public T setAlpha(float alpha) {
        if (alpha < 0 || alpha > 1) {
            throw new PosterException("alpha must be between 0 and 1");
        }
        this.alpha = alpha;
        return (T) this;
    }

    /**
     * 设置元素标识
     *
     * @param id 元素标识
     * @return 当前元素
     */
    public T setId(String id) {
        this.id = id;
        return (T) this;
    }

    /**
     * 设置绘制层级
     *
     * @param zIndex 绘制层级
     * @return 当前元素
     */
    public T setZIndex(int zIndex) {
        this.zIndex = zIndex;
        return (T) this;
    }

    public T setRotate(int rotate) {
        this.rotate = rotate;
        return (T) this;
    }

    /**
     * 位置，有相对位置和绝对位置，本质上都是通过算法计算出绘制的起始点
     *
     * @param position 位置
     * @return
     */
    public T setPosition(Position position) {
        this.position = position;
        return (T) this;
    }

    /**
     * 设置绘制的其实位置，复用父类提供的 setPosition 方法，简化配置
     *
     * @param point 起始坐标点
     */
    public T setPosition(Point point) {
        setPosition(AbsolutePosition.of(point, Direction.TOP_LEFT));
        return (T) this;
    }

    public T setGradient(Gradient gradient) {
        this.gradient = gradient;
        return (T) this;
    }

    public T setShadow(Shadow shadow) {
        this.shadow = shadow;
        return (T) this;
    }

    public ComposeElement in(AbstractElement element) {
        return follow(element, RelativeDirection.IN, true);
    }

    public ComposeElement left(AbstractElement element) {
        return follow(element, RelativeDirection.LEFT, true);
    }

    public ComposeElement right(AbstractElement element) {
        return follow(element, RelativeDirection.RIGHT, true);
    }

    public ComposeElement top(AbstractElement element) {
        return follow(element, RelativeDirection.TOP, true);
    }

    public ComposeElement bottom(AbstractElement element) {
        return follow(element, RelativeDirection.BOTTOM, true);
    }

    public ComposeElement next(AbstractElement element, RelativeDirection direction, boolean strict) {
        ComposeElement composeElement;
        if (element instanceof ComposeElement) {
            composeElement = (ComposeElement) element;
            composeElement.next(element, direction, strict);
        } else {
            composeElement = ComposeElement.of(this);
            composeElement.next(element, direction, strict);
        }
        return composeElement;
    }

    public ComposeElement follow(AbstractElement element, RelativeDirection direction, boolean strict) {
        ComposeElement composeElement;
        if (element instanceof ComposeElement) {
            composeElement = (ComposeElement) element;
            composeElement.follow(element, direction, strict);
        } else {
            composeElement = ComposeElement.of(this);
            composeElement.follow(element, direction, strict);
        }
        return composeElement;
    }

    @Override
    public Point render(PosterContext context, int posterWidth, int posterHeight) {
        beforeRender(context);
        Dimension dimension = calculateDimension(context, posterWidth, posterHeight);
        Point coordinatePoint = doRender(context, dimension, posterWidth, posterHeight);
        afterRender(context);
        return coordinatePoint;
    }

    /**
     * 计算元素尺寸
     */
    public abstract Dimension calculateDimension(PosterContext context, int posterWidth, int posterHeight);

    /**
     * 在当前布局约束下测量元素局部尺寸，不修改元素 position
     *
     * @param context 布局上下文
     * @return 局部尺寸，point 固定为 (0, 0)
     */
    public Dimension measure(LayoutContext context) {
        if (context == null) {
            throw new PosterException("layout context can not be null");
        }
        LayoutConstraints constraints = context.getConstraints();
        Dimension original = calculateDimension(context.getPosterContext(),
                constraints.getMaxWidth(), constraints.getMaxHeight());
        // 测量结果只保留尺寸与绘制偏移，坐标统一归零，实际位置交由父容器解析
        Dimension result = Dimension.builder()
                .width(original.getWidth())
                .height(original.getHeight())
                .xOffset(original.getXOffset())
                .yOffset(original.getYOffset())
                .point(Point.of(0, 0))
                .build();
        if (original.getRotateWidth() != 0 || original.getRotateHeight() != 0) {
            result.setRotateWidth(original.getRotateWidth());
            result.setRotateHeight(original.getRotateHeight());
        }
        return result;
    }

    /**
     * 执行渲染
     */
    public abstract Point doRender(PosterContext context, Dimension dimension, int posterWidth, int posterHeight);

    /**
     * 渲染之前，做一些默认配置
     */
    public void beforeRender(PosterContext context) {
        AlphaComposite alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha);
        context.getGraphics().setComposite(alphaComposite);
    }

    public void afterRender(PosterContext context) {
        context.getGraphics().setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0F));
    }

    public void gradient(PosterContext context, Dimension dimension) {
        if (gradient != null) {
            context.getGraphics().setPaint(this.gradient.toGradient(dimension));
        }
    }

    /**
     * 开始旋转变换
     *
     * @param context   上下文
     * @param dimension 元素尺寸
     * @return 原始 AffineTransform，rotate=0 时返回 null
     */
    protected AffineTransform beginRotate(PosterContext context, Dimension dimension) {
        if (this.rotate == 0) {
            return null;
        }
        Graphics2D g = context.getGraphics();
        AffineTransform original = g.getTransform();
        Point pt = dimension.getPoint();
        int cx = pt.getX() + dimension.getWidth() / 2;
        int cy = pt.getY() + dimension.getHeight() / 2;
        g.rotate(Math.toRadians(this.rotate), cx, cy);
        return original;
    }

    /**
     * 恢复旋转变换
     *
     * @param context  上下文
     * @param original 原始 AffineTransform
     */
    protected void endRotate(PosterContext context, AffineTransform original) {
        if (original != null) {
            context.getGraphics().setTransform(original);
        }
    }

    /**
     * 绘制阴影
     *
     * @param context 上下文
     * @param shape   元素形状
     */
    protected void applyShadow(PosterContext context, Shape shape) {
        if (shadow == null) {
            return;
        }
        shadow.apply(context.getGraphics(), shape);
    }
}
