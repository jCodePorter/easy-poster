package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.template.ElementNode;

/**
 * 元素编解码器
 *
 * @author biaoy
 * @since 0.3.0
 */
public interface ElementCodec {

    /**
     * 元素类型名称
     *
     * @return 元素类型名称
     */
    String type();

    /**
     * 将模板节点解码为元素
     *
     * @param node    元素节点
     * @param context 解码上下文
     * @return 元素
     */
    IElement decode(ElementNode node, DecodeContext context);

    /**
     * 将元素编码为模板节点，暂不支持导出时返回 null
     *
     * @param element 元素
     * @return 元素节点
     */
    default ElementNode encode(IElement element) {
        return null;
    }
}
