package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.basic.CircleElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.model.LineStyle;
import com.bytefuture.easy.poster.template.ColorParser;
import com.bytefuture.easy.poster.template.ElementNode;

import java.util.Map;

/**
 * 圆形元素编解码器
 *
 * @author biaoy
 * @since 0.3.0
 */
public class CircleCodec implements ElementCodec {

    /**
     * 圆形元素专属字段
     */
    private static final String[] KEYS = {"radius", "width", "height", "border"};

    @Override
    public String type() {
        return "circle";
    }

    @Override
    public IElement decode(ElementNode node, DecodeContext context) {
        String path = context.getPath();
        ElementSupport.checkKeys(node, context, KEYS);

        Integer radius = ElementSupport.optionalInt(node, "radius", path);
        Integer width = ElementSupport.optionalInt(node, "width", path);
        Integer height = ElementSupport.optionalInt(node, "height", path);

        CircleElement element;
        if (radius != null && (width != null || height != null)) {
            throw new TemplateException(path, "radius and width/height are mutually exclusive");
        }
        if (radius != null) {
            element = new CircleElement(radius);
        } else if (width != null && height != null) {
            element = new CircleElement(width, height);
        } else {
            throw new TemplateException(path + ".radius", "radius or width/height is required");
        }

        Map<String, Object> border = ElementSupport.optionalMap(node, "border", path);
        if (border != null) {
            applyBorder(element, border, path + ".border", context);
        }
        ElementSupport.applyCommon(element, node, context);
        return element;
    }

    private void applyBorder(CircleElement element, Map<String, Object> border, String path,
                             DecodeContext context) {
        ElementSupport.checkMapKeys(border, path, context, "size", "color", "style");
        Object size = border.get("size");
        if (size != null) {
            if (!(size instanceof Number)) {
                throw new TemplateException(path + ".size", "field must be a number");
            }
            element.setBorderSize(((Number) size).intValue());
        }
        String color = ElementSupport.toStringValue(border.get("color"), path + ".color");
        if (color != null) {
            element.setBorderColor(ColorParser.parse(color, path + ".color"));
        }
        String style = ElementSupport.toStringValue(border.get("style"), path + ".style");
        if (style != null) {
            element.setBorderStyle(ElementSupport.parseEnum(LineStyle.class, style, path + ".style"));
        }
    }
}
