package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.special.FivePointedStarElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.template.ElementNode;

/**
 * 五角星元素编解码器
 *
 * @author biaoy
 * @since 0.3.0
 */
public class FivePointedStarCodec implements ElementCodec {

    /**
     * 五角星元素专属字段
     */
    private static final String[] KEYS = {"radius", "borderSize"};

    @Override
    public String type() {
        return "fivePointedStar";
    }

    @Override
    public IElement decode(ElementNode node, DecodeContext context) {
        String path = context.getPath();
        ElementSupport.checkKeys(node, context, KEYS);

        int radius = ElementSupport.requiredInt(node, "radius", path);
        if (radius <= 0) {
            throw new TemplateException(path + ".radius", "radius must be greater than 0");
        }
        FivePointedStarElement element = new FivePointedStarElement(radius);
        Integer borderSize = ElementSupport.optionalInt(node, "borderSize", path);
        if (borderSize != null) {
            element.setBorderSize(borderSize);
        }
        ElementSupport.applyCommon(element, node, context);
        return element;
    }
}
