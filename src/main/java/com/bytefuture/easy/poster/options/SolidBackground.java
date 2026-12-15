package com.bytefuture.easy.poster.options;

import com.bytefuture.easy.poster.exception.PosterException;

import java.awt.*;

/**
 * 纯色背景
 *
 * @author biaoy
 * @since 2026/12/13
 */
public class SolidBackground implements Background {

    /**
     * 背景颜色
     */
    private final Color color;

    /**
     * 使用指定颜色创建纯色背景
     *
     * @param color 背景颜色
     */
    public SolidBackground(Color color) {
        if (color == null) {
            throw new PosterException("background color can not be null");
        }
        this.color = color;
    }

    @Override
    public void paint(Graphics2D graphics, int width, int height) {
        graphics.setColor(color);
        graphics.fillRect(0, 0, width, height);
    }

    /**
     * 获取背景颜色
     *
     * @return 背景颜色
     */
    public Color getColor() {
        return color;
    }
}
