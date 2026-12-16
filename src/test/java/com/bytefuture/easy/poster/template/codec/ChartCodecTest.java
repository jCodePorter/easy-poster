package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.chart.BarChartElement;
import com.bytefuture.easy.poster.element.chart.FunnelChartElement;
import com.bytefuture.easy.poster.element.chart.LineChartElement;
import com.bytefuture.easy.poster.element.chart.PieChartElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.template.PosterTemplate;
import com.bytefuture.easy.poster.template.TemplateParser;
import com.bytefuture.easy.poster.template.TemplateRenderOptions;
import com.bytefuture.easy.poster.template.TemplateRenderer;
import org.junit.Test;

import java.awt.image.BufferedImage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 图表元素编解码功能测试
 *
 * @author biaoy
 * @since 0.3.0
 */
public class ChartCodecTest {

    private final TemplateParser parser = new TemplateParser();

    @Test
    public void testDecodeBarChart() {
        BarChartElement element = (BarChartElement) decode("{\"type\":\"barChart\",\"width\":400,\"height\":300,"
                + "\"categories\":[\"一月\",\"二月\"],"
                + "\"series\":[{\"name\":\"销量\",\"values\":[12,20],\"color\":\"#4ECDC4\"}],"
                + "\"title\":\"月度销量\",\"showGrid\":false,\"yAxisTickCount\":4,"
                + "\"padding\":{\"top\":10,\"right\":10,\"bottom\":10,\"left\":10},"
                + "\"valueRange\":{\"min\":0,\"max\":30},\"barArc\":6}");

        assertEquals(400, element.getWidth());
        assertEquals(300, element.getHeight());
    }

    @Test
    public void testDecodeLineChart() {
        LineChartElement element = (LineChartElement) decode("{\"type\":\"lineChart\",\"width\":400,\"height\":300,"
                + "\"categories\":[\"Q1\",\"Q2\",\"Q3\"],"
                + "\"series\":[{\"name\":\"收入\",\"values\":[10,30,20]}],"
                + "\"smoothTension\":0.4,\"smoothAlgorithm\":\"MONOTONE\",\"lineStrokeWidth\":3,\"markerRadius\":4}");

        assertEquals(400, element.getWidth());
    }

    @Test
    public void testDecodePieChart() {
        PieChartElement element = (PieChartElement) decode("{\"type\":\"pieChart\",\"width\":400,\"height\":300,"
                + "\"slices\":[{\"name\":\"A\",\"value\":30,\"color\":\"#FF6B6B\"},{\"name\":\"B\",\"value\":70}],"
                + "\"mode\":\"DONUT\",\"legendDisplayMode\":\"NAME_VALUE\",\"donutInnerRadiusRatio\":0.5,"
                + "\"palette\":[\"#FF6B6B\",\"#4ECDC4\"]}");

        assertEquals(400, element.getWidth());
    }

    @Test
    public void testDecodeFunnelChart() {
        FunnelChartElement element = (FunnelChartElement) decode("{\"type\":\"funnelChart\",\"width\":400,\"height\":300,"
                + "\"data\":[{\"name\":\"访问\",\"value\":100},{\"name\":\"下单\",\"value\":40}],"
                + "\"labelDisplayMode\":\"PERCENT\",\"showLegend\":false}");

        assertEquals(400, element.getWidth());
    }

    @Test
    public void testRenderBarChartNotBlank() {
        EasyPoster poster = toPoster("{\"type\":\"barChart\",\"width\":320,\"height\":200,"
                + "\"categories\":[\"A\",\"B\",\"C\"],"
                + "\"series\":[{\"name\":\"S\",\"values\":[10,20,15]}]}");

        BufferedImage image = poster.asImage();
        int colored = 0;
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                if ((image.getRGB(x, y) & 0xFFFFFF) != 0xFFFFFF) {
                    colored++;
                }
            }
        }
        assertTrue(colored > 1000);
    }

    @Test
    public void testBarChartMissingCategories() {
        assertPath("{\"type\":\"barChart\",\"width\":400,\"height\":300,"
                + "\"series\":[{\"name\":\"S\",\"values\":[1]}]}", "elements[0].categories");
    }

    @Test
    public void testBarChartInvalidSeriesValues() {
        assertPath("{\"type\":\"barChart\",\"width\":400,\"height\":300,"
                + "\"categories\":[\"A\"],\"series\":[{\"name\":\"S\",\"values\":\"oops\"}]}",
                "elements[0].series[0].values");
    }

    @Test
    public void testPieChartMissingSliceName() {
        assertPath("{\"type\":\"pieChart\",\"width\":400,\"height\":300,"
                + "\"slices\":[{\"value\":30}]}", "elements[0].slices[0].name");
    }

    @Test
    public void testChartUnknownFieldStrict() {
        assertPath("{\"type\":\"lineChart\",\"width\":400,\"height\":300,"
                + "\"categories\":[\"A\"],\"series\":[{\"name\":\"S\",\"values\":[1]}],\"bogus\":1}",
                "elements[0].bogus");
    }

    @Test
    public void testChartUnknownFieldLoose() {
        EasyPoster poster = TemplateRenderer.toPoster(parser.parse(template(
                        "{\"type\":\"lineChart\",\"width\":400,\"height\":300,"
                                + "\"categories\":[\"A\"],\"series\":[{\"name\":\"S\",\"values\":[1]}],\"bogus\":1}")),
                null, TemplateRenderOptions.builder().strictKeys(false).build());

        assertEquals(1, poster.getElements().size());
    }

    private Object decode(String elementJson) {
        return toPoster(elementJson).getElements().get(0);
    }

    private EasyPoster toPoster(String elementJson) {
        PosterTemplate template = parser.parse(template(elementJson));
        return TemplateRenderer.toPoster(template, null);
    }

    private void assertPath(String elementJson, String expectedPath) {
        try {
            toPoster(elementJson);
            fail("expected TemplateException");
        } catch (TemplateException e) {
            assertEquals(expectedPath, e.getPath());
        }
    }

    private String template(String elementJson) {
        return "{\"width\":400,\"height\":300,\"elements\":[" + elementJson + "]}";
    }
}
