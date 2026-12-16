package com.bytefuture.easy.poster.layout;

import com.bytefuture.easy.poster.element.AbstractElement;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.Dimension;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.geometry.Position;
import com.bytefuture.easy.poster.model.PosterContext;
import lombok.Getter;

/**
 * 布局测量上下文，提供约束测量与内容区局部定位能力
 *
 * @author biaoy
 * @since 0.4.0
 */
@Getter
public class LayoutContext {

    /**
     * 最大嵌套层数
     */
    private static final int MAX_DEPTH = 32;

    /**
     * 海报渲染上下文
     */
    private final PosterContext posterContext;

    /**
     * 当前布局约束
     */
    private final LayoutConstraints constraints;

    /**
     * 当前嵌套深度
     */
    private final int depth;

    /**
     * 创建根布局上下文
     *
     * @param posterContext 海报渲染上下文
     * @param constraints   布局约束
     */
    public LayoutContext(PosterContext posterContext, LayoutConstraints constraints) {
        this(posterContext, constraints, 0);
    }

    /**
     * 创建指定嵌套深度的布局上下文
     *
     * @param posterContext 海报渲染上下文
     * @param constraints   布局约束
     * @param depth         嵌套深度
     */
    public LayoutContext(PosterContext posterContext, LayoutConstraints constraints, int depth) {
        if (posterContext == null) {
            throw new PosterException("poster context can not be null");
        }
        if (constraints == null) {
            throw new PosterException("layout constraints can not be null");
        }
        if (depth < 0 || depth > MAX_DEPTH) {
            // 限制容器嵌套深度，防止非法自引用导致递归栈溢出
            throw new PosterException("layout nesting depth exceeds limit: " + MAX_DEPTH);
        }
        this.posterContext = posterContext;
        this.constraints = constraints;
        this.depth = depth;
    }

    /**
     * 测量元素在当前约束下的局部尺寸，结果坐标原点固定为 (0, 0)
     *
     * @param element 待测量元素
     * @return 局部尺寸
     */
    public Dimension measure(AbstractElement<?> element) {
        if (element == null) {
            throw new PosterException("layout element can not be null");
        }
        return element.measure(this);
    }

    /**
     * 将子元素位置解析为内容区局部坐标，不修改元素自身 position
     *
     * @param element        待定位元素
     * @param availableWidth 内容区宽度
     * @param availableHeight 内容区高度
     * @param elementWidth   元素宽度
     * @param elementHeight  元素高度
     * @return 内容区局部坐标
     */
    public Point resolvePosition(AbstractElement<?> element, int availableWidth,
                                 int availableHeight, int elementWidth, int elementHeight) {
        if (element == null) {
            throw new PosterException("layout element can not be null");
        }
        Position position = element.getPosition();
        if (position == null) {
            return Point.of(0, 0);
        }
        return position.calculate(availableWidth, availableHeight, elementWidth, elementHeight);
    }

    /**
     * 创建下一层嵌套上下文
     *
     * @param maxWidth  下一层可用最大宽度
     * @param maxHeight 下一层可用最大高度
     * @return 嵌套布局上下文
     */
    public LayoutContext nested(int maxWidth, int maxHeight) {
        return new LayoutContext(posterContext, LayoutConstraints.of(maxWidth, maxHeight), depth + 1);
    }
}
