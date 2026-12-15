package com.bytefuture.easy.poster.template;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 渐变节点
 *
 * @author biaoy
 * @since 0.3.0
 */
@Getter
@Setter
@ToString
public class GradientNode {

    /**
     * 颜色组，至少两个
     */
    private String[] colors;

    /**
     * 渐变方向
     */
    private String direction;

    /**
     * 渐变类型，LINEAR/RADIAL
     */
    private String type;

    /**
     * 渐变色位置
     */
    private float[] fractions;
}
