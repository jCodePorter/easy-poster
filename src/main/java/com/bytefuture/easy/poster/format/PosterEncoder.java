package com.bytefuture.easy.poster.format;

import com.bytefuture.easy.poster.options.PosterOptions;

import java.awt.image.BufferedImage;
import java.io.OutputStream;

/**
 * 海报输出编码器
 *
 * @author biaoy
 * @since 0.3.0
 */
public interface PosterEncoder {

    /**
     * 编码器对应的输出格式
     *
     * @return 输出格式
     */
    OutputFormat format();

    /**
     * 将渲染好的图片编码到输出流
     *
     * @param image   渲染好的图片
     * @param options 画布配置
     * @param out     输出流
     * @throws Exception 编码异常
     */
    void encode(BufferedImage image, PosterOptions options, OutputStream out) throws Exception;
}
