package com.bytefuture.easy.poster.ui.template;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.template.PosterTemplate;
import com.bytefuture.easy.poster.template.TemplateParser;
import com.bytefuture.easy.poster.template.TemplateRenderer;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * 图表模板 UI 输出测试
 *
 * @author biaoy
 * @since 0.3.0
 */
public class ChartTemplateOutputTest {

    /**
     * 渲染包含四类图表的模板，输出 PNG 与 PDF
     */
    @Test
    public void testChartTemplateOutput() {
        String json = "{"
                + "\"version\":1,\"width\":750,\"height\":1000,"
                + "\"background\":{\"type\":\"solid\",\"color\":\"#F7F9FC\"},"
                + "\"elements\":["
                + "{\"type\":\"barChart\",\"width\":340,\"height\":430,\"title\":\"${barTitle}\","
                + "\"categories\":[\"一月\",\"二月\",\"三月\",\"四月\"],"
                + "\"series\":[{\"name\":\"线上\",\"values\":[120,200,150,240],\"color\":\"#4E7DF0\"},"
                + "{\"name\":\"线下\",\"values\":[80,110,190,140],\"color\":\"#4ECDC4\"}],"
                + "\"showValueLabel\":false,\"barArc\":6,"
                + "\"position\":{\"mode\":\"absolute\",\"x\":20,\"y\":20}},"
                + "{\"type\":\"lineChart\",\"width\":340,\"height\":430,\"title\":\"${lineTitle}\","
                + "\"categories\":[\"Q1\",\"Q2\",\"Q3\",\"Q4\"],"
                + "\"series\":[{\"name\":\"营收\",\"values\":[30,60,45,80],\"color\":\"#FF6B6B\"},"
                + "{\"name\":\"成本\",\"values\":[20,35,40,50],\"color\":\"#7B61FF\"}],"
                + "\"smoothTension\":0.4,\"lineStrokeWidth\":3,\"markerRadius\":4,"
                + "\"position\":{\"mode\":\"absolute\",\"x\":390,\"y\":20}},"
                + "{\"type\":\"pieChart\",\"width\":340,\"height\":430,\"title\":\"${pieTitle}\","
                + "\"mode\":\"DONUT\",\"legendDisplayMode\":\"NAME_VALUE\",\"donutInnerRadiusRatio\":0.5,"
                + "\"slices\":[{\"name\":\"服装\",\"value\":35,\"color\":\"#4E7DF0\"},"
                + "{\"name\":\"数码\",\"value\":30,\"color\":\"#4ECDC4\"},"
                + "{\"name\":\"家居\",\"value\":20,\"color\":\"#FFC542\"},"
                + "{\"name\":\"其他\",\"value\":15,\"color\":\"#FF6B6B\"}],"
                + "\"position\":{\"mode\":\"absolute\",\"x\":20,\"y\":480}},"
                + "{\"type\":\"funnelChart\",\"width\":340,\"height\":430,\"title\":\"${funnelTitle}\","
                + "\"labelDisplayMode\":\"NAME_VALUE\","
                + "\"data\":[{\"name\":\"曝光\",\"value\":1000,\"color\":\"#4E7DF0\"},"
                + "{\"name\":\"点击\",\"value\":620,\"color\":\"#4ECDC4\"},"
                + "{\"name\":\"加购\",\"value\":300,\"color\":\"#FFC542\"},"
                + "{\"name\":\"下单\",\"value\":120,\"color\":\"#FF6B6B\"}],"
                + "\"position\":{\"mode\":\"absolute\",\"x\":390,\"y\":480}}"
                + "]}";

        PosterTemplate template = new TemplateParser().parse(json);
        Map<String, Object> data = new HashMap<>();
        data.put("barTitle", "月度销量");
        data.put("lineTitle", "季度趋势");
        data.put("pieTitle", "品类占比");
        data.put("funnelTitle", "转化漏斗");

        EasyPoster poster = TemplateRenderer.toPoster(template, data);
        new java.io.File("output/templates").mkdirs();
        poster.asFile("png", "output/templates/template_charts.png");
        poster.asFile("pdf", "output/templates/template_charts.pdf");
    }
}
