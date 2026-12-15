package com.bytefuture.easy.poster.options;

import com.bytefuture.easy.poster.model.Gradient;

import java.awt.*;

/**
 * 背景工厂
 *
 * @author biaoy
 * @since 2026/12/13
 */
public final class Backgrounds {

    private Backgrounds() {

    }

    /**
     * 创建白色背景
     *
     * @return 白色背景
     */
    public static Background white() {
        return new SolidBackground(Color.WHITE);
    }

    /**
     * 创建透明背景
     *
     * @return 透明背景
     */
    public static Background transparent() {
        return TransparentBackground.INSTANCE;
    }

    /**
     * 创建纯色背景
     *
     * @param color 背景颜色
     * @return 纯色背景
     */
    public static Background solid(Color color) {
        return new SolidBackground(color);
    }

    /**
     * 创建图片背景，默认等比铺满
     *
     * @param src 图片地址
     * @return 图片背景
     */
    public static Background image(String src) {
        return new ImageBackground(src, Fit.COVER);
    }

    /**
     * 创建图片背景
     *
     * @param src 图片地址
     * @param fit 适配方式
     * @return 图片背景
     */
    public static Background image(String src, Fit fit) {
        return new ImageBackground(src, fit);
    }

    /**
     * 创建渐变背景
     *
     * @param gradient 渐变配置
     * @return 渐变背景
     */
    public static Background gradient(Gradient gradient) {
        return new GradientBackground(gradient);
    }
}
