package com.bytefuture.easy.poster.template;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * 海报模板
 *
 * @author biaoy
 * @since 0.3.0
 */
@Getter
@Setter
@ToString
public class PosterTemplate {

    /**
     * 模板版本，当前仅支持 1
     */
    private int version = 1;

    /**
     * 画布宽度
     */
    private Integer width;

    /**
     * 画布高度
     */
    private Integer height;

    /**
     * 背景配置
     */
    private BackgroundNode background;

    /**
     * 元素列表
     */
    private List<ElementNode> elements = new ArrayList<>();
}
