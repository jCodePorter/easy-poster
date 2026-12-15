package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.options.PosterOptions;
import com.bytefuture.easy.poster.template.TemplateRenderOptions;
import lombok.Getter;

/**
 * 模板元素解码上下文
 *
 * @author biaoy
 * @since 0.3.0
 */
@Getter
public class DecodeContext {

    /**
     * 画布配置
     */
    private final PosterOptions posterOptions;

    /**
     * 模板渲染选项
     */
    private final TemplateRenderOptions renderOptions;

    /**
     * 元素注册表
     */
    private final ElementRegistry registry;

    /**
     * 当前元素路径
     */
    private final String path;

    /**
     * 构造解码上下文
     *
     * @param posterOptions 画布配置
     * @param renderOptions 模板渲染选项
     * @param registry      元素注册表
     * @param path          当前元素路径
     */
    public DecodeContext(PosterOptions posterOptions, TemplateRenderOptions renderOptions,
                         ElementRegistry registry, String path) {
        this.posterOptions = posterOptions;
        this.renderOptions = renderOptions;
        this.registry = registry;
        this.path = path;
    }

    /**
     * 复制上下文并替换元素路径
     *
     * @param path 新的元素路径
     * @return 新的解码上下文
     */
    public DecodeContext withPath(String path) {
        return new DecodeContext(posterOptions, renderOptions, registry, path);
    }
}
