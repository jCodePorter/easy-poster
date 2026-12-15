package com.bytefuture.easy.poster.options;

import com.bytefuture.easy.poster.geometry.Dimension;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.model.Gradient;

import java.awt.*;

/**
 * 渐变背景
 *
 * @author biaoy
 * @since 2026/12/13
 */
public class GradientBackground implements Background {

    /**
     * 渐变配置
     */
    private final Gradient gradient;

    /**
     * 使用渐变配置创建背景
     *
     * @param gradient 渐变配置
     */
    public GradientBackground(Gradient gradient) {
        if (gradient == null) {
            throw new PosterException("background gradient can not be null");
        }
        this.gradient = gradient;
    }

    @Override
    public void paint(Graphics2D graphics, int width, int height) {
        Dimension dimension = Dimension.builder()
                .point(Point.ORIGIN_COORDINATE)
                .width(width)
                .height(height)
                .build();
        Paint original = graphics.getPaint();
        graphics.setPaint(gradient.toGradient(dimension));
        graphics.fillRect(0, 0, width, height);
        graphics.setPaint(original);
    }

    /**
     * 获取渐变配置
     *
     * @return 渐变配置
     */
    public Gradient getGradient() {
        return gradient;
    }
}
