package com.bytefuture.easy.poster.options;

import com.bytefuture.easy.poster.exception.PosterException;

/**
 * 画布配置
 *
 * @author biaoy
 * @since 2026/12/13
 */
public final class PosterOptions {

    /**
     * 默认分辨率
     */
    private static final int DEFAULT_DPI = 96;

    /**
     * 海报宽度
     */
    private final int width;

    /**
     * 海报高度
     */
    private final int height;

    /**
     * 分辨率，用于 PDF 等物理尺寸换算
     */
    private final int dpi;

    /**
     * 画布背景
     */
    private final Background background;

    private PosterOptions(Builder builder) {
        this.width = builder.width;
        this.height = builder.height;
        this.dpi = builder.dpi;
        this.background = builder.background;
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
     * 获取海报宽度
     *
     * @return 海报宽度
     */
    public int getWidth() {
        return width;
    }

    /**
     * 获取海报高度
     *
     * @return 海报高度
     */
    public int getHeight() {
        return height;
    }

    /**
     * 获取分辨率
     *
     * @return 分辨率
     */
    public int getDpi() {
        return dpi;
    }

    /**
     * 获取画布背景
     *
     * @return 画布背景
     */
    public Background getBackground() {
        return background;
    }

    /**
     * 画布配置构建器
     *
     * @author biaoy
     * @since 2026/12/13
     */
    public static final class Builder {

        /**
         * 海报宽度
         */
        private int width;

        /**
         * 海报高度
         */
        private int height;

        /**
         * 分辨率
         */
        private int dpi = DEFAULT_DPI;

        /**
         * 画布背景，默认白色
         */
        private Background background = Backgrounds.white();

        private Builder() {

        }

        /**
         * 设置海报宽度
         *
         * @param width 海报宽度
         * @return 当前构建器
         */
        public Builder width(int width) {
            this.width = width;
            return this;
        }

        /**
         * 设置海报高度
         *
         * @param height 海报高度
         * @return 当前构建器
         */
        public Builder height(int height) {
            this.height = height;
            return this;
        }

        /**
         * 同时设置海报宽高
         *
         * @param width  海报宽度
         * @param height 海报高度
         * @return 当前构建器
         */
        public Builder size(int width, int height) {
            this.width = width;
            this.height = height;
            return this;
        }

        /**
         * 设置分辨率
         *
         * @param dpi 分辨率
         * @return 当前构建器
         */
        public Builder dpi(int dpi) {
            this.dpi = dpi;
            return this;
        }

        /**
         * 设置画布背景
         *
         * @param background 画布背景
         * @return 当前构建器
         */
        public Builder background(Background background) {
            this.background = background;
            return this;
        }

        /**
         * 构建画布配置
         *
         * @return 画布配置
         */
        public PosterOptions build() {
            if (width <= 0) {
                throw new PosterException("poster width must be greater than 0");
            }
            if (height <= 0) {
                throw new PosterException("poster height must be greater than 0");
            }
            if (dpi <= 0) {
                throw new PosterException("poster dpi must be greater than 0");
            }
            if (background == null) {
                throw new PosterException("poster background can not be null");
            }
            return new PosterOptions(this);
        }
    }
}
