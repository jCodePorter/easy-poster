package com.bytefuture.easy.poster.template;

/**
 * 数据绑定缺失值处理策略
 *
 * @author biaoy
 * @since 0.3.0
 */
public enum MissingValuePolicy {

    /**
     * 缺失键直接抛出异常
     */
    STRICT,

    /**
     * 缺失键替换为空串
     */
    EMPTY
}
