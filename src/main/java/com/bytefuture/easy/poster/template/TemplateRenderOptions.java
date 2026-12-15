package com.bytefuture.easy.poster.template;

import lombok.Getter;

/**
 * 模板渲染选项
 *
 * @author biaoy
 * @since 0.3.0
 */
@Getter
public class TemplateRenderOptions {

    /**
     * 是否严格校验未知字段
     */
    private final boolean strictKeys;

    /**
     * 数据绑定缺失值处理策略
     */
    private final MissingValuePolicy missingValuePolicy;

    private TemplateRenderOptions(boolean strictKeys, MissingValuePolicy missingValuePolicy) {
        this.strictKeys = strictKeys;
        this.missingValuePolicy = missingValuePolicy;
    }

    /**
     * 创建构建器
     *
     * @return 构建器
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 默认选项：严格校验未知字段，缺失值报错
     *
     * @return 默认选项
     */
    public static TemplateRenderOptions defaults() {
        return builder().build();
    }

    /**
     * 模板渲染选项构建器
     */
    public static class Builder {

        /**
         * 是否严格校验未知字段
         */
        private boolean strictKeys = true;

        /**
         * 数据绑定缺失值处理策略
         */
        private MissingValuePolicy missingValuePolicy = MissingValuePolicy.STRICT;

        /**
         * 设置是否严格校验未知字段
         *
         * @param strictKeys 是否严格校验未知字段
         * @return 当前构建器
         */
        public Builder strictKeys(boolean strictKeys) {
            this.strictKeys = strictKeys;
            return this;
        }

        /**
         * 设置数据绑定缺失值处理策略
         *
         * @param missingValuePolicy 缺失值处理策略
         * @return 当前构建器
         */
        public Builder missingValuePolicy(MissingValuePolicy missingValuePolicy) {
            this.missingValuePolicy = missingValuePolicy;
            return this;
        }

        /**
         * 构建模板渲染选项
         *
         * @return 模板渲染选项
         */
        public TemplateRenderOptions build() {
            MissingValuePolicy policy = missingValuePolicy == null ? MissingValuePolicy.STRICT : missingValuePolicy;
            return new TemplateRenderOptions(strictKeys, policy);
        }
    }
}
