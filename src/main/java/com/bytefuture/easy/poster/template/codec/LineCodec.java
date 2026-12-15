package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.basic.LineElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.ArrowDirection;
import com.bytefuture.easy.poster.model.LineCap;
import com.bytefuture.easy.poster.model.LineStyle;
import com.bytefuture.easy.poster.template.ElementNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 线段元素编解码器
 *
 * @author biaoy
 * @since 0.3.0
 */
public class LineCodec implements ElementCodec {

    /**
     * 线段元素专属字段
     */
    private static final String[] KEYS = {
            "start", "end", "points", "borderSize", "lineStyle", "arrow", "lineCap", "dashPattern"
    };

    @Override
    public String type() {
        return "line";
    }

    @Override
    public IElement decode(ElementNode node, DecodeContext context) {
        String path = context.getPath();
        ElementSupport.checkKeys(node, context, KEYS);

        List<Object> points = ElementSupport.optionalList(node, "points", path);
        Map<String, Object> start = ElementSupport.optionalMap(node, "start", path);
        Map<String, Object> end = ElementSupport.optionalMap(node, "end", path);

        LineElement element;
        if (points != null) {
            if (start != null || end != null) {
                throw new TemplateException(path, "points and start/end are mutually exclusive");
            }
            element = new LineElement(parsePoints(points, path + ".points", context));
        } else {
            if (start == null || end == null) {
                throw new TemplateException(path, "start and end are required");
            }
            element = new LineElement(parsePoint(start, path + ".start", context),
                    parsePoint(end, path + ".end", context));
        }

        Integer borderSize = ElementSupport.optionalInt(node, "borderSize", path);
        if (borderSize != null) {
            element.setBorderSize(borderSize);
        }
        LineStyle lineStyle = ElementSupport.optionalEnum(LineStyle.class, node, "lineStyle", path);
        if (lineStyle != null) {
            element.setLineStyle(lineStyle);
        }
        LineCap lineCap = ElementSupport.optionalEnum(LineCap.class, node, "lineCap", path);
        if (lineCap != null) {
            element.setLineCap(lineCap);
        }
        Map<String, Object> arrow = ElementSupport.optionalMap(node, "arrow", path);
        if (arrow != null) {
            applyArrow(element, arrow, path + ".arrow", context);
        }
        Object dashPattern = node.getProperties().get("dashPattern");
        if (dashPattern != null) {
            element.setDashPattern(ElementSupport.toFloatArray(dashPattern, path + ".dashPattern"));
        }
        ElementSupport.applyCommon(element, node, context);
        return element;
    }

    private List<Point> parsePoints(List<Object> points, String path, DecodeContext context) {
        if (points.size() < 2) {
            throw new TemplateException(path, "points must contain at least 2 points");
        }
        List<Point> result = new ArrayList<>();
        for (int i = 0; i < points.size(); i++) {
            Object item = points.get(i);
            if (!(item instanceof Map)) {
                throw new TemplateException(path + "[" + i + "]", "point must be an object");
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> point = (Map<String, Object>) item;
            result.add(parsePoint(point, path + "[" + i + "]", context));
        }
        return result;
    }

    private Point parsePoint(Map<String, Object> point, String path, DecodeContext context) {
        ElementSupport.checkMapKeys(point, path, context, "x", "y");
        Object x = point.get("x");
        Object y = point.get("y");
        if (!(x instanceof Number) || !(y instanceof Number)) {
            throw new TemplateException(path, "x and y are required and must be numbers");
        }
        return Point.of(((Number) x).intValue(), ((Number) y).intValue());
    }

    private void applyArrow(LineElement element, Map<String, Object> arrow, String path,
                            DecodeContext context) {
        ElementSupport.checkMapKeys(arrow, path, context, "direction", "size");
        String direction = ElementSupport.toStringValue(arrow.get("direction"), path + ".direction");
        if (direction != null) {
            element.setArrow(ElementSupport.parseEnum(ArrowDirection.class, direction, path + ".direction"));
        }
        Object size = arrow.get("size");
        if (size != null) {
            if (!(size instanceof Number)) {
                throw new TemplateException(path + ".size", "field must be a number");
            }
            element.setArrowSize(((Number) size).intValue());
        }
    }
}
