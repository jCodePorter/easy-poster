package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.special.RegularPolygonElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.template.ElementNode;

/**
 * 正多边形元素编解码器
 *
 * @author biaoy
 * @since 0.3.0
 */
public class RegularPolygonCodec implements ElementCodec {

    /**
     * 正多边形元素专属字段
     */
    private static final String[] KEYS = {"radius", "edges"};

    @Override
    public String type() {
        return "regularPolygon";
    }

    @Override
    public IElement decode(ElementNode node, DecodeContext context) {
        String path = context.getPath();
        ElementSupport.checkKeys(node, context, KEYS);

        int radius = ElementSupport.requiredInt(node, "radius", path);
        int edges = ElementSupport.requiredInt(node, "edges", path);
        if (radius <= 0) {
            throw new TemplateException(path + ".radius", "radius must be greater than 0");
        }
        if (edges < 3) {
            throw new TemplateException(path + ".edges", "edges must be greater than or equal to 3");
        }
        RegularPolygonElement element = new RegularPolygonElement(radius, edges);
        ElementSupport.applyCommon(element, node, context);
        return element;
    }
}
