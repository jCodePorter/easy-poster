package com.bytefuture.easy.poster.model;

import java.awt.*;

/**
 * 线段端点样式
 *
 * @author biaoy
 * @since 2026/06/02
 */
public enum LineCap {
    BUTT(BasicStroke.CAP_BUTT),
    ROUND(BasicStroke.CAP_ROUND),
    SQUARE(BasicStroke.CAP_SQUARE);

    private final int awtCap;

    LineCap(int awtCap) {
        this.awtCap = awtCap;
    }

    public int toAwtCap() {
        return awtCap;
    }
}