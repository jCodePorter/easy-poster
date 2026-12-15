package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.chart.BarChartElement;
import com.bytefuture.easy.poster.element.chart.base.ChartSeries;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.template.ElementNode;

import java.awt.Insets;
import java.util.List;

/**
 * 柱状图元素编解码器
 *
 * @author biaoy
 * @since 0.3.0
 */
public class BarChartCodec implements ElementCodec {

    /**
     * 柱状图元素专属字段
     */
    private static final String[] KEYS = {
            "width", "height", "categories", "series", "stacked", "percentStacked",
            "showStackTotalLabel", "valueRange", "yAxisTickCount", "axisStrokeWidth",
            "title", "showTitle", "showLegend", "showGrid", "showAxis", "showValueLabel",
            "padding", "backgroundColor", "axisColor", "gridColor", "labelColor", "valueLabelColor",
            "titleFontSize", "labelFontSize", "legendFontSize", "valueLabelFontSize",
            "legendItemGap", "legendMarkerSize", "maxBarWidth", "minBarWidth", "barArc",
            "categoryGapRatio", "barGapRatio"
    };

    @Override
    public String type() {
        return "barChart";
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
        BarChartElement element = new BarChartElement(width, height);
        element.setCategories(ChartSupport.requiredCategories(node, path));
        for (ChartSeries series : ChartSupport.requiredSeries(node, path, context)) {
            element.addSeries(series);
        }

        ChartSupport.ifPresentString(node, "title", path, element::setTitle);
        ChartSupport.ifPresentBoolean(node, "showTitle", path, element::setShowTitle);
        ChartSupport.ifPresentBoolean(node, "showLegend", path, element::setShowLegend);
        ChartSupport.ifPresentBoolean(node, "showGrid", path, element::setShowGrid);
        ChartSupport.ifPresentBoolean(node, "showAxis", path, element::setShowAxis);
        ChartSupport.ifPresentBoolean(node, "showValueLabel", path, element::setShowValueLabel);
        ChartSupport.ifPresentBoolean(node, "stacked", path, element::setStacked);
        ChartSupport.ifPresentBoolean(node, "percentStacked", path, element::setPercentStacked);
        ChartSupport.ifPresentBoolean(node, "showStackTotalLabel", path, element::setShowStackTotalLabel);
        ChartSupport.ifPresentInt(node, "yAxisTickCount", path, element::setYAxisTickCount);
        ChartSupport.ifPresentInt(node, "axisStrokeWidth", path, element::setAxisStrokeWidth);
        ChartSupport.ifPresentInt(node, "titleFontSize", path, element::setTitleFontSize);
        ChartSupport.ifPresentInt(node, "labelFontSize", path, element::setLabelFontSize);
        ChartSupport.ifPresentInt(node, "legendFontSize", path, element::setLegendFontSize);
        ChartSupport.ifPresentInt(node, "valueLabelFontSize", path, element::setValueLabelFontSize);
        ChartSupport.ifPresentInt(node, "legendItemGap", path, element::setLegendItemGap);
        ChartSupport.ifPresentInt(node, "legendMarkerSize", path, element::setLegendMarkerSize);
        ChartSupport.ifPresentInt(node, "maxBarWidth", path, element::setMaxBarWidth);
        ChartSupport.ifPresentInt(node, "minBarWidth", path, element::setMinBarWidth);
        ChartSupport.ifPresentInt(node, "barArc", path, element::setBarArc);
        ChartSupport.ifPresentDouble(node, "categoryGapRatio", path, element::setCategoryGapRatio);
        ChartSupport.ifPresentDouble(node, "barGapRatio", path, element::setBarGapRatio);
        ChartSupport.ifPresentColor(node, "backgroundColor", path, element::setBackgroundColor);
        ChartSupport.ifPresentColor(node, "axisColor", path, element::setAxisColor);
        ChartSupport.ifPresentColor(node, "gridColor", path, element::setGridColor);
        ChartSupport.ifPresentColor(node, "labelColor", path, element::setLabelColor);
        ChartSupport.ifPresentColor(node, "valueLabelColor", path, element::setValueLabelColor);

        Insets padding = ChartSupport.optionalPadding(node, path, context);
        if (padding != null) {
            element.setPadding(padding);
        }
        Double[] valueRange = ChartSupport.optionalValueRange(node, path, context);
        if (valueRange != null) {
            element.setValueRange(valueRange[0], valueRange[1]);
        }
        ElementSupport.applyCommon(element, node, context);
        return element;
    }
}
