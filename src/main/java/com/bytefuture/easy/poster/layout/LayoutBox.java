package com.bytefuture.easy.poster.layout;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 局部坐标布局盒，描述元素在容器内容区中的位置与尺寸
 *
 * @author biaoy
 * @since 0.4.0
 */
@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LayoutBox {

    /**
     * 相对内容区原点的 X 坐标
     */
    private int x;

    /**
     * 相对内容区原点的 Y 坐标
     */
    private int y;

    /**
     * 宽度
     */
    private int width;

    /**
     * 高度
     */
    private int height;
}
