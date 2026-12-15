package com.bytefuture.easy.poster.format;

import com.bytefuture.easy.poster.exception.PosterException;

/**
 * 输出格式
 *
 * @author biaoy
 * @since 0.3.0
 */
public enum OutputFormat {

    /**
     * PNG 图片
     */
    PNG,

    /**
     * JPG 图片
     */
    JPG,

    /**
     * JPEG 图片
     */
    JPEG,

    /**
     * PDF 文档
     */
    PDF;

    /**
     * 根据格式名称解析输出格式，忽略大小写
     *
     * @param format 格式名称
     * @return 输出格式
     */
    public static OutputFormat of(String format) {
        if (format == null || format.trim().isEmpty()) {
            throw new PosterException("output format can not be empty");
        }
        String normalized = format.trim().toUpperCase();
        for (OutputFormat value : values()) {
            if (value.name().equals(normalized)) {
                return value;
            }
        }
        throw new PosterException("unsupported output format: " + format);
    }

    /**
     * 是否为 JPG 或 JPEG 格式
     *
     * @return true 表示 JPG/JPEG
     */
    public boolean isJpeg() {
        return this == JPG || this == JPEG;
    }
}
