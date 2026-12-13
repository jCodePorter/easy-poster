package com.bytefuture.easy.poster.model;

import java.awt.*;
import java.util.function.Function;

/**
 * 线段风格
 *
 * @author biaoy
 * @since 2025/03/22
 */
public enum LineStyle {

    DASH(i -> {
        // 10 像素实线，5 像素空白
        float[] dashPattern = {10, 5};
        return new BasicStroke(i, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, dashPattern, 0);
    }, new float[]{10, 5}),

    DOT(i -> {
        // 2 像素实线，5 像素空白
        float[] dotPattern = {2, 5};
        return new BasicStroke(i, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10, dotPattern, 0);
    }, new float[]{2, 5}),

    DASH_DOT(i -> {
        // 10 像素实线，5 像素空白，2 像素实线，5 像素空白
        float[] dashDotPattern = {10, 5, 2, 5};
        return new BasicStroke(i, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_BEVEL, 10, dashDotPattern, 0);
    }, new float[]{10, 5, 2, 5});

    private final Function<Integer, BasicStroke> convert;
    private final float[] dashPattern;

    LineStyle(Function<Integer, BasicStroke> convert, float[] dashPattern) {
        this.convert = convert;
        this.dashPattern = dashPattern;
    }

    public BasicStroke toStroke(int width) {
        return convert.apply(width);
    }

    public BasicStroke toStroke(int width, int cap) {
        return new BasicStroke(width, cap, BasicStroke.JOIN_MITER, 10f, dashPattern, 0f);
    }
}
