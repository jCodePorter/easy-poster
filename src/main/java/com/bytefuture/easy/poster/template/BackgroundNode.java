package com.bytefuture.easy.poster.template;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 背景节点
 *
 * @author biaoy
 * @since 0.3.0
 */
@Getter
@Setter
@ToString
public class BackgroundNode {

    /**
     * 背景类型：solid/transparent/image/gradient
     */
    private String type;

    /**
     * 纯色背景颜色
     */
    private String color;

    /**
     * 图片背景地址
     */
    private String src;

    /**
     * 图片背景适配方式
     */
    private String fit;

    /**
     * 渐变颜色组
     */
    private String[] colors;

    /**
     * 渐变方向
     */
    private String direction;

    /**
     * 渐变类型，LINEAR/RADIAL
     */
    private String gradientType;

    /**
     * 渐变色位置
     */
    private float[] fractions;
}
