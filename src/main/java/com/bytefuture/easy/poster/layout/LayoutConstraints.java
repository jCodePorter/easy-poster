package com.bytefuture.easy.poster.layout;

import com.bytefuture.easy.poster.exception.PosterException;
import lombok.Getter;

/**
 * 布局测量约束，描述容器内容区可用的最大宽高
 *
 * @author biaoy
 * @since 0.4.0
 */
@Getter
public final class LayoutConstraints {

    /**
     * 可用最大宽度
     */
    private final int maxWidth;

    /**
     * 可用最大高度
     */
    private final int maxHeight;

    private LayoutConstraints(int maxWidth, int maxHeight) {
        if (maxWidth < 0 || maxHeight < 0) {
            throw new PosterException("layout constraints can not be negative");
        }
        this.maxWidth = maxWidth;
        this.maxHeight = maxHeight;
    }

    /**
     * 创建布局约束
     *
     * @param maxWidth  可用最大宽度
     * @param maxHeight 可用最大高度
     * @return 布局约束
     */
    public static LayoutConstraints of(int maxWidth, int maxHeight) {
        return new LayoutConstraints(maxWidth, maxHeight);
    }
}
