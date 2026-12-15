package com.bytefuture.easy.poster.options;

import java.awt.*;

/**
 * 透明背景，画布保留透明通道
 *
 * @author biaoy
 * @since 2026/12/13
 */
public class TransparentBackground implements Background {

    /**
     * 共享实例
     */
    public static final TransparentBackground INSTANCE = new TransparentBackground();

    private TransparentBackground() {

    }

    @Override
    public void paint(Graphics2D graphics, int width, int height) {
        // 透明背景不绘制任何内容
    }
}
