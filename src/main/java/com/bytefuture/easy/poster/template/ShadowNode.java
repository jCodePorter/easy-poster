package com.bytefuture.easy.poster.template;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 阴影节点
 *
 * @author biaoy
 * @since 0.3.0
 */
@Getter
@Setter
@ToString
public class ShadowNode {

    /**
     * 阴影颜色
     */
    private String color;

    /**
     * x 轴偏移
     */
    private Integer offsetX;

    /**
     * y 轴偏移
     */
    private Integer offsetY;

    /**
     * 模糊半径
     */
    private Integer blurRadius;
}
