package com.bytefuture.easy.poster.options;

import java.awt.*;

/**
 * 画布背景
 *
 * @author biaoy
 * @since 2026/12/13
 */
@FunctionalInterface
public interface Background {

    /**
     * 绘制背景
     *
     * @param graphics 画布图形对象
     * @param width    画布宽度
     * @param height   画布高度
     * @throws Exception 背景资源加载或绘制失败
     */
    void paint(Graphics2D graphics, int width, int height) throws Exception;
}
