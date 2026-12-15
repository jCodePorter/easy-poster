package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.model.CornerRadius;
import com.bytefuture.easy.poster.model.LineStyle;
import com.bytefuture.easy.poster.template.ColorParser;
import com.bytefuture.easy.poster.template.ElementNode;

import java.util.Map;

/**
 * 矩形元素编解码器
 *
 * @author biaoy
 * @since 0.3.0
 */
public class RectangleCodec implements ElementCodec {

    /**
     * 矩形元素专属字段
     */
    private static final String[] KEYS = {
            "width", "height", "arc", "arcWidth", "arcHeight", "cornerRadius", "border"
    };

    @Override
    public String type() {
        return "rectangle";
    }

    @Override
    public IElement decode(ElementNode node, DecodeContext context) {
        String path = context.getPath();
        ElementSupport.checkKeys(node, context, KEYS);

        int width = ElementSupport.requiredInt(node, "width", path);
        int height = ElementSupport.requiredInt(node, "height", path);
        if (width <= 0 || height <= 0) {
            throw new TemplateException(path, "width and height must be greater than 0");
        }
        RectangleElement element = new RectangleElement(width, height);

        Integer arc = ElementSupport.optionalInt(node, "arc", path);
        if (arc != null) {
            element.setArc(arc);
        }
        Integer arcWidth = ElementSupport.optionalInt(node, "arcWidth", path);
        Integer arcHeight = ElementSupport.optionalInt(node, "arcHeight", path);
        if (arcWidth != null || arcHeight != null) {
            int finalArcWidth = arcWidth == null ? 0 : arcWidth;
            int finalArcHeight = arcHeight == null ? 0 : arcHeight;
            element.setArc(finalArcWidth, finalArcHeight);
        }
        Object cornerRadius = node.getProperties().get("cornerRadius");
        if (cornerRadius != null) {
            element.setCornerRadius(parseCornerRadius(cornerRadius, path + ".cornerRadius"));
        }
        Map<String, Object> border = ElementSupport.optionalMap(node, "border", path);
        if (border != null) {
            applyBorder(element, border, path + ".border", context);
        }
        ElementSupport.applyCommon(element, node, context);
        return element;
    }

    private CornerRadius parseCornerRadius(Object value, String path) {
        if (value instanceof Number) {
            return CornerRadius.of(((Number) value).intValue());
        }
        if (value instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> radius = (Map<String, Object>) value;
            return CornerRadius.of(mapInt(radius, "topLeft", path), mapInt(radius, "topRight", path),
                    mapInt(radius, "bottomRight", path), mapInt(radius, "bottomLeft", path));
        }
        throw new TemplateException(path, "cornerRadius must be a number or object");
    }

    private void applyBorder(RectangleElement element, Map<String, Object> border, String path,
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

    private int mapInt(Map<String, Object> map, String key, String path) {
        Object value = map.get(key);
        if (value == null) {
            return 0;
        }
        if (!(value instanceof Number)) {
            throw new TemplateException(path + "." + key, "field must be a number");
        }
        return ((Number) value).intValue();
    }
}
