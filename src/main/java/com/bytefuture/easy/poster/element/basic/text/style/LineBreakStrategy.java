package com.bytefuture.easy.poster.element.basic.text.style;

/**
 * 文本断行策略
 *
 * @author biaoy
 * @since 0.4.1
 */
public enum LineBreakStrategy {

    /**
     * 贪心断行，逐 token 填充当前行，默认策略
     */
    GREEDY,

    /**
     * Knuth-Plass 全局最优断行，均衡行宽并考虑避头尾惩罚
     */
    KNUTH_PLASS
}
