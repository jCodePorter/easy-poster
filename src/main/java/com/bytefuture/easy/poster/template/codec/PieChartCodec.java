package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.chart.PieChartElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.template.ElementNode;

import java.awt.Insets;
import java.util.List;

/**
 * 饼图元素编解码器
 *
 * @author biaoy
 * @since 0.3.0
 */
public class PieChartCodec implements ElementCodec {

    /**
     * 饼图元素专属字段
     */
    private static final String[] KEYS = {
            "width", "height", "slices", "mode", "legendDisplayMode", "labelDisplayMode",
            "showLegend", "showLabel", "showTitle", "title", "startAngle",
            "donutInnerRadiusRatio", "roseInnerRadiusRatio", "minLabelAngle", "minLabelBand",
            "palette", "padding", "backgroundColor", "labelColor",
            "titleFontSize", "legendFontSize", "labelFontSize", "legendItemGap", "legendMarkerSize"
    };

    @Override
    public String type() {
        return "pieChart";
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
        PieChartElement element = new PieChartElement(width, height);
        element.setSlices(ChartSupport.requiredChartData(node, "slices", path, context));

        ChartSupport.ifPresentString(node, "title", path, element::setTitle);
        ChartSupport.ifPresentBoolean(node, "showTitle", path, element::setShowTitle);
        ChartSupport.ifPresentBoolean(node, "showLegend", path, element::setShowLegend);
        ChartSupport.ifPresentBoolean(node, "showLabel", path, element::setShowLabel);
        ChartSupport.ifPresentDouble(node, "startAngle", path, element::setStartAngle);
        ChartSupport.ifPresentDouble(node, "donutInnerRadiusRatio", path, element::setDonutInnerRadiusRatio);
        ChartSupport.ifPresentDouble(node, "roseInnerRadiusRatio", path, element::setRoseInnerRadiusRatio);
        ChartSupport.ifPresentDouble(node, "minLabelAngle", path, element::setMinLabelAngle);
        ChartSupport.ifPresentInt(node, "minLabelBand", path, element::setMinLabelBand);
        ChartSupport.ifPresentInt(node, "titleFontSize", path, element::setTitleFontSize);
        ChartSupport.ifPresentInt(node, "legendFontSize", path, element::setLegendFontSize);
        ChartSupport.ifPresentInt(node, "labelFontSize", path, element::setLabelFontSize);
        ChartSupport.ifPresentInt(node, "legendItemGap", path, element::setLegendItemGap);
        ChartSupport.ifPresentInt(node, "legendMarkerSize", path, element::setLegendMarkerSize);
        ChartSupport.ifPresentEnum(PieChartElement.PieChartMode.class, node, "mode", path, element::setMode);
        ChartSupport.ifPresentEnum(PieChartElement.DisplayMode.class, node, "legendDisplayMode", path,
                element::setLegendDisplayMode);
        ChartSupport.ifPresentEnum(PieChartElement.DisplayMode.class, node, "labelDisplayMode", path,
                element::setLabelDisplayMode);
        ChartSupport.ifPresentColor(node, "backgroundColor", path, element::setBackgroundColor);
        ChartSupport.ifPresentColor(node, "labelColor", path, element::setLabelColor);

        Insets padding = ChartSupport.optionalPadding(node, path, context);
        if (padding != null) {
            element.setPadding(padding);
        }
        List<java.awt.Color> palette = ChartSupport.optionalPalette(node, path);
        if (palette != null) {
            element.setPalette(palette);
        }
        ElementSupport.applyCommon(element, node, context);
        return element;
    }
}
