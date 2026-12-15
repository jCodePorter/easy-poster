package com.bytefuture.easy.poster.options;

/**
 * 背景图片适配方式
 *
 * @author biaoy
 * @since 2026/12/13
 */
public enum Fit {

    /**
     * 等比铺满，超出部分居中裁剪
     */
    COVER,

    /**
     * 等比完整显示，不足部分居中留白
     */
    CONTAIN,

    /**
     * 按原始尺寸重复平铺
     */
    TILE,

    /**
     * 拉伸填满，不保持宽高比
     */
    FILL
}
