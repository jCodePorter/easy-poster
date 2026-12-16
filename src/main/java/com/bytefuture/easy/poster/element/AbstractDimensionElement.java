package com.bytefuture.easy.poster.element;

import com.bytefuture.easy.poster.geometry.Dimension;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.layout.LayoutConstraints;
import com.bytefuture.easy.poster.layout.LayoutContext;
import com.bytefuture.easy.poster.model.PosterContext;
import com.bytefuture.easy.poster.utils.RotateUtils;
import lombok.Getter;

/**
 * 有明确宽高尺寸的元素
 *
 * @author biaoy
 * @since 2025/03/17
 */
@Getter
public abstract class AbstractDimensionElement<T extends AbstractDimensionElement>
        extends AbstractRepeatableElement<T> implements IElement {

    /**
     * 宽度
     */
    protected int width;

    /**
     * 高度
     */
    protected int height;

    @Override
    public Dimension calculateDimension(PosterContext context, int posterWidth, int posterHeight) {
        Point point = Point.ORIGIN_COORDINATE;

        int realWidth = width == 0 ? posterWidth : width;
        int realHeight = height == 0 ? posterHeight : height;
        if (position != null) {
            point = position.calculate(posterWidth, posterHeight, realWidth, realHeight);
        }
        Dimension result = Dimension.builder()
                .width(realWidth)
                .height(realHeight)
                .point(point)
                .build();
        if (this.rotate != 0) {
            int[] newBounds = RotateUtils.newBounds(realWidth, realHeight, this.rotate);
            result.setRotateWidth(newBounds[0]);
            result.setRotateHeight(newBounds[1]);
        }
        return result;
    }

    @Override
    public Dimension measure(LayoutContext context) {
        LayoutConstraints constraints = context.getConstraints();
        // 宽高未指定时填充当前布局约束的可用区域
        int realWidth = width == 0 ? constraints.getMaxWidth() : width;
        int realHeight = height == 0 ? constraints.getMaxHeight() : height;
        Dimension result = Dimension.builder()
                .width(realWidth)
                .height(realHeight)
                .point(Point.of(0, 0))
                .build();
        if (this.rotate != 0) {
            int[] newBounds = RotateUtils.newBounds(realWidth, realHeight, this.rotate);
            result.setRotateWidth(newBounds[0]);
            result.setRotateHeight(newBounds[1]);
        }
        return result;
    }
}
