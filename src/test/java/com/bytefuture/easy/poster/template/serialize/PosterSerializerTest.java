package com.bytefuture.easy.poster.template.serialize;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.advance.FlexContainer;
import com.bytefuture.easy.poster.element.basic.ImageElement;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.basic.text.style.LineBreakStrategy;
import com.bytefuture.easy.poster.element.chart.BarChartElement;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Margin;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.options.Backgrounds;
import com.bytefuture.easy.poster.options.PosterOptions;
import com.bytefuture.easy.poster.template.PosterTemplate;
import com.bytefuture.easy.poster.template.TemplateParser;
import com.bytefuture.easy.poster.template.TemplateRenderer;
import org.junit.Test;

import java.awt.image.BufferedImage;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 模板序列化功能测试
 *
 * @author biaoy
 * @since 0.3.0
 */
public class PosterSerializerTest {

    @Test
    public void testRoundTripTemplate() {
        String json = "{\"version\":1,\"width\":400,\"height\":300,"
                + "\"background\":{\"type\":\"solid\",\"color\":\"#F5F7FA\"},"
                + "\"elements\":["
                + "{\"type\":\"text\",\"text\":\"往返测试\",\"fontSize\":28,\"color\":\"#1F2D3D\","
                + "\"textAlign\":\"CENTER\",\"letterSpacing\":2,"
                + "\"position\":{\"mode\":\"relative\",\"anchor\":\"TOP_CENTER\",\"margin\":{\"top\":20}}},"
                + "{\"type\":\"image\",\"src\":\"classpath:logo.png\",\"width\":80,\"height\":80,"
                + "\"clip\":{\"shape\":\"CIRCLE\"},\"border\":{\"size\":3,\"color\":\"#FFFFFF\"},"
                + "\"position\":{\"mode\":\"absolute\",\"x\":20,\"y\":180}},"
                + "{\"type\":\"rectangle\",\"width\":120,\"height\":60,\"arcWidth\":12,\"arcHeight\":12,"
                + "\"color\":\"#4E7DF0\",\"alpha\":0.8,"
                + "\"position\":{\"mode\":\"absolute\",\"x\":130,\"y\":190}},"
                + "{\"type\":\"circle\",\"width\":40,\"height\":40,\"color\":\"#4ECDC4\","
                + "\"position\":{\"mode\":\"absolute\",\"x\":270,\"y\":200}},"
                + "{\"type\":\"line\",\"start\":{\"x\":20,\"y\":270},\"end\":{\"x\":380,\"y\":270},"
                + "\"borderSize\":2,\"lineStyle\":\"DASH\",\"arrow\":{\"direction\":\"END\",\"size\":10}},"
                + "{\"type\":\"qrcode\",\"content\":\"https://example.com\",\"width\":40,\"height\":40,"
                + "\"position\":{\"mode\":\"absolute\",\"x\":330,\"y\":190}},"
                + "{\"type\":\"fivePointedStar\",\"radius\":16,\"color\":\"#FF6B6B\","
                + "\"position\":{\"mode\":\"absolute\",\"x\":60,\"y\":230}},"
                + "{\"type\":\"regularPolygon\",\"radius\":18,\"edges\":6,\"color\":\"#FFC542\","
                + "\"position\":{\"mode\":\"absolute\",\"x\":330,\"y\":240}}"
                + "]}";

        PosterTemplate template = new TemplateParser().parse(json);
        EasyPoster poster = TemplateRenderer.toPoster(template, null);
        BufferedImage expected = poster.asImage();

        String exported = PosterSerializer.toJson(poster);
        assertTrue(exported.contains("\"text\""));
        assertTrue(exported.contains("\"qrcode\""));
        assertFalse(exported.contains("\"properties\""));

        PosterTemplate roundTrip = new TemplateParser().parse(exported);
        BufferedImage actual = TemplateRenderer.render(roundTrip, null);

        assertEquals(expected.getWidth(), actual.getWidth());
        assertEquals(expected.getHeight(), actual.getHeight());
        for (int x = 0; x < expected.getWidth(); x++) {
            for (int y = 0; y < expected.getHeight(); y++) {
                assertEquals("pixel mismatch at " + x + "," + y,
                        expected.getRGB(x, y), actual.getRGB(x, y));
            }
        }
    }

    @Test
    public void testDefaultsOmitted() {
        EasyPoster poster = new EasyPoster(200, 100);
        poster.addElement(new TextElement("hi"));

        String json = PosterSerializer.toJson(poster);

        assertFalse(json.contains("\"alpha\""));
        assertFalse(json.contains("\"rotate\""));
        assertFalse(json.contains("\"position\""));
        assertFalse(json.contains("\"gradient\""));
        assertFalse(json.contains("\"shadow\""));
        assertFalse(json.contains("\"stroke\""));
        assertFalse(json.contains("\"autoFit\""));
        assertFalse(json.contains("\"lineBreakStrategy\""));
        com.bytefuture.easy.poster.template.ElementNode textNode =
                new TemplateParser().parse(json).getElements().get(0);
        assertFalse(textNode.getProperties().containsKey("width"));
        assertFalse(textNode.getProperties().containsKey("height"));
        assertFalse(textNode.getProperties().containsKey("stroke"));
        assertFalse(textNode.getProperties().containsKey("autoFit"));
    }

    @Test
    public void testEnhancedTextExportAndRoundTrip() {
        EasyPoster poster = new EasyPoster(560, 300);
        TextElement box = new TextElement("文本导出往返测试")
                .setFontName("Dialog")
                .setFontSize(26)
                .setLineHeight(32)
                .setWidth(280)
                .setHeight(110)
                .setTextAlign(com.bytefuture.easy.poster.model.TextAlign.CENTER)
                .setVerticalAlign(com.bytefuture.easy.poster.model.VerticalAlign.CENTER)
                .setTextOverflow(com.bytefuture.easy.poster.element.basic.text.style.TextOverflow.ELLIPSIS)
                .setColor("#1F2D3D")
                .setTextStroke("#FFFFFF", 3)
                .setShadow(com.bytefuture.easy.poster.model.Shadow.of("#66000000", 3, 4, 5))
                .setLineBreakStrategy(LineBreakStrategy.KNUTH_PLASS)
                .setPosition(AbsolutePosition.of(Point.of(20, 20)));
        poster.addElement(box);

        TextElement autoFit = new TextElement("宽高自适应多行文本内容")
                .setFontName("Dialog")
                .setFontSize(34)
                .setLineHeight(38)
                .setTextAlign(com.bytefuture.easy.poster.model.TextAlign.CENTER)
                .setColor("#1E3A8A")
                .setAutoFitText(200, 110, 12)
                .setPosition(AbsolutePosition.of(Point.of(320, 20)));
        poster.addElement(autoFit);

        String json = PosterSerializer.toJson(poster);
        assertTrue(json.contains("\"width\":280"));
        assertTrue(json.contains("\"height\":110"));
        assertTrue(json.contains("\"stroke\":{\"color\":\"#FFFFFF\",\"width\":3}"));
        assertTrue(json.contains("\"targetWidth\":200"));
        assertTrue(json.contains("\"targetHeight\":110"));
        assertTrue(json.contains("\"minFontSize\":12"));
        assertTrue(json.contains("\"lineBreakStrategy\":\"KNUTH_PLASS\""));

        PosterTemplate template = new TemplateParser().parse(json);
        EasyPoster restored = TemplateRenderer.toPoster(template, null);
        BufferedImage expected = poster.asImage();
        BufferedImage actual = restored.asImage();
        assertEquals(expected.getWidth(), actual.getWidth());
        assertEquals(expected.getHeight(), actual.getHeight());
        for (int x = 0; x < expected.getWidth(); x++) {
            for (int y = 0; y < expected.getHeight(); y++) {
                assertEquals("pixel mismatch at " + x + "," + y,
                        expected.getRGB(x, y), actual.getRGB(x, y));
            }
        }

        TextElement restoredBox = (TextElement) restored.getElements().get(0);
        assertEquals(Integer.valueOf(280), restoredBox.getBlockStyle().getWidth());
        assertEquals(Integer.valueOf(110), restoredBox.getBlockStyle().getHeight());
        assertEquals(3, restoredBox.getBlockStyle().getStroke().getWidth());
        assertEquals(LineBreakStrategy.KNUTH_PLASS,
                restoredBox.getBlockStyle().getLineBreakStrategy());
        TextElement restoredAutoFit = (TextElement) restored.getElements().get(1);
        assertEquals(Integer.valueOf(110), restoredAutoFit.getBlockStyle().getAutoFitTargetHeight());
    }

    @Test
    public void testGradientBackgroundRoundTrip() {
        PosterOptions options = PosterOptions.builder().size(100, 100)
                .background(Backgrounds.gradient(com.bytefuture.easy.poster.model.Gradient.of(
                        new String[]{"#FF0000", "#0000FF"},
                        com.bytefuture.easy.poster.model.GradientDirection.TOP_BOTTOM)))
                .build();
        EasyPoster poster = new EasyPoster(options);

        String json = PosterSerializer.toJson(poster);

        assertTrue(json.contains("\"gradient\""));
        assertTrue(json.contains("\"TOP_BOTTOM\""));
        BufferedImage image = TemplateRenderer.render(new TemplateParser().parse(json), null);
        int top = image.getRGB(50, 0);
        assertTrue(((top >> 16) & 0xFF) > (top & 0xFF));
    }

    @Test
    public void testUnsupportedChartElement() {
        EasyPoster poster = new EasyPoster(200, 100);
        poster.addElement(new BarChartElement(100, 100)
                .setCategories(Collections.singletonList("A"))
                .addSeries("S", Collections.singletonList(1)));

        try {
            PosterSerializer.toJson(poster);
            fail("expected PosterException");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("not supported for export"));
        }
    }

    @Test
    public void testContainerExportRoundTrip() {
        EasyPoster poster = new EasyPoster(300, 200);
        FlexContainer flex = FlexContainer.of(240, 120)
                .setPadding(Margin.of(8))
                .setColor(java.awt.Color.WHITE)
                .setPosition(AbsolutePosition.of(Point.of(20, 20)))
                .setId("flex")
                .setZIndex(2);
        flex.addChild(new RectangleElement(40, 40)
                .setColor(java.awt.Color.RED)
                .setId("child")
                .setZIndex(1));
        poster.addElement(flex);

        String json = PosterSerializer.toJson(poster);

        assertTrue(json.contains("\"type\":\"flex\""));
        assertTrue(json.contains("\"children\""));
        assertTrue(json.contains("\"id\":\"flex\""));
        assertTrue(json.contains("\"zIndex\":2"));
        assertTrue(json.contains("\"id\":\"child\""));
        assertTrue(json.contains("\"zIndex\":1"));
        assertFalse(json.contains("\"gap\""));
        assertFalse(json.contains("\"clip\""));
        assertFalse(json.contains("\"properties\""));

        BufferedImage expected = poster.asImage();
        BufferedImage actual = TemplateRenderer.render(new TemplateParser().parse(json), null);
        assertEquals(expected.getWidth(), actual.getWidth());
        assertEquals(expected.getHeight(), actual.getHeight());
        for (int x = 0; x < expected.getWidth(); x++) {
            for (int y = 0; y < expected.getHeight(); y++) {
                assertEquals("pixel mismatch at " + x + "," + y,
                        expected.getRGB(x, y), actual.getRGB(x, y));
            }
        }
    }

    @Test
    public void testImageWithoutSource() {
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
        try {
            PosterSerializer.serialize(Collections.singletonList(new ImageElement(image)),
                    PosterOptions.builder().size(100, 100).build());
            fail("expected PosterException");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("source is required"));
        }
    }
}
