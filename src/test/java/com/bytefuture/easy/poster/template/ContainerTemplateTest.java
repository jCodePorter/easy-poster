package com.bytefuture.easy.poster.template;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.advance.FlexContainer;
import com.bytefuture.easy.poster.element.advance.GridContainer;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Margin;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.CornerRadius;
import com.bytefuture.easy.poster.model.ItemAlign;
import com.bytefuture.easy.poster.model.JustifyContent;
import com.bytefuture.easy.poster.template.serialize.PosterSerializer;
import org.junit.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * 容器模板渲染功能测试
 *
 * @author biaoy
 * @since 0.4.0
 */
public class ContainerTemplateTest {

    private final TemplateParser parser = new TemplateParser();

    @Test
    public void testContainerTemplatePaddingAndChild() {
        String json = "{\"version\":1,\"width\":300,\"height\":200,\"elements\":[{"
                + "\"type\":\"container\",\"width\":200,\"height\":120,\"padding\":10,"
                + "\"color\":\"#EEEEEE\",\"position\":{\"mode\":\"absolute\",\"x\":20,\"y\":30},"
                + "\"children\":[{\"type\":\"rectangle\",\"width\":40,\"height\":40,\"color\":\"#FF0000\"}]"
                + "}]}";

        BufferedImage image = TemplateRenderer.render(parser.parse(json), null);

        assertEquals(Color.decode("#FF0000").getRGB(), image.getRGB(35, 45));
        assertEquals(Color.decode("#EEEEEE").getRGB(), image.getRGB(25, 35));
        assertEquals(Color.WHITE.getRGB(), image.getRGB(15, 25));
    }

    @Test
    public void testContainerTemplateClip() {
        String json = "{\"version\":1,\"width\":200,\"height\":200,\"elements\":[{"
                + "\"type\":\"container\",\"width\":100,\"height\":100,\"clip\":true,"
                + "\"position\":{\"mode\":\"absolute\",\"x\":0,\"y\":0},"
                + "\"children\":[{\"type\":\"rectangle\",\"width\":150,\"height\":150,\"color\":\"#0000FF\","
                + "\"position\":{\"mode\":\"absolute\",\"x\":50,\"y\":50}}]}]}";

        BufferedImage image = TemplateRenderer.render(parser.parse(json), null);

        assertEquals(Color.decode("#0000FF").getRGB(), image.getRGB(80, 80));
        assertEquals(Color.WHITE.getRGB(), image.getRGB(140, 140));
        assertEquals(Color.WHITE.getRGB(), image.getRGB(30, 30));
    }

    @Test
    public void testFlexTemplateWrap() {
        String json = "{\"version\":1,\"width\":300,\"height\":200,\"elements\":[{"
                + "\"type\":\"flex\",\"width\":140,\"height\":120,\"gap\":10,\"wrap\":true,"
                + "\"position\":{\"mode\":\"absolute\",\"x\":10,\"y\":10},\"children\":["
                + "{\"type\":\"rectangle\",\"width\":60,\"height\":30,\"color\":\"#FF0000\"},"
                + "{\"type\":\"rectangle\",\"width\":60,\"height\":30,\"color\":\"#00FF00\"},"
                + "{\"type\":\"rectangle\",\"width\":60,\"height\":30,\"color\":\"#0000FF\"}"
                + "]}]}";

        BufferedImage image = TemplateRenderer.render(parser.parse(json), null);

        assertEquals(Color.decode("#FF0000").getRGB(), image.getRGB(20, 25));
        assertEquals(Color.decode("#00FF00").getRGB(), image.getRGB(95, 25));
        assertEquals(Color.decode("#0000FF").getRGB(), image.getRGB(20, 65));
        assertEquals(Color.WHITE.getRGB(), image.getRGB(95, 65));
    }

    @Test
    public void testGridTemplateAlign() {
        String json = "{\"version\":1,\"width\":300,\"height\":200,\"elements\":[{"
                + "\"type\":\"grid\",\"width\":120,\"height\":100,\"columns\":2,\"gap\":10,"
                + "\"horizontalAlign\":\"CENTER\",\"verticalAlign\":\"CENTER\","
                + "\"position\":{\"mode\":\"absolute\",\"x\":10,\"y\":10},\"children\":["
                + "{\"type\":\"rectangle\",\"width\":20,\"height\":20,\"color\":\"#FF0000\"},"
                + "{\"type\":\"rectangle\",\"width\":20,\"height\":20,\"color\":\"#0000FF\"}"
                + "]}]}";

        BufferedImage image = TemplateRenderer.render(parser.parse(json), null);

        assertEquals(Color.decode("#FF0000").getRGB(), image.getRGB(30, 60));
        assertEquals(Color.decode("#0000FF").getRGB(), image.getRGB(95, 60));
    }

    @Test
    public void testDirectConstructRoundTrip() {
        EasyPoster poster = new EasyPoster(300, 220);
        FlexContainer flex = FlexContainer.of(240, 100)
                .setPadding(Margin.of(8))
                .setColor(Color.decode("#EEEEEE"))
                .setCornerRadius(CornerRadius.of(10))
                .setGap(6)
                .setJustifyContent(JustifyContent.CENTER)
                .setAlignItems(ItemAlign.CENTER)
                .setPosition(AbsolutePosition.of(Point.of(30, 20)))
                .setId("flex")
                .setZIndex(2);
        flex.addChild(new RectangleElement(40, 40).setColor(Color.RED).setZIndex(2));
        flex.addChild(new RectangleElement(40, 40).setColor(Color.GREEN).setZIndex(1));
        poster.addElement(flex);

        GridContainer grid = GridContainer.of(240, 80)
                .setColumns(3)
                .setGap(4)
                .setHorizontalAlign(ItemAlign.CENTER)
                .setVerticalAlign(ItemAlign.CENTER)
                .setPosition(AbsolutePosition.of(Point.of(30, 130)))
                .setId("grid");
        grid.addChild(new RectangleElement(20, 20).setColor(Color.BLUE));
        grid.addChild(new RectangleElement(20, 20).setColor(Color.MAGENTA));
        poster.addElement(grid);

        BufferedImage expected = poster.asImage();
        String json = PosterSerializer.toJson(poster);
        assertTrue(json.contains("\"type\":\"flex\""));
        assertTrue(json.contains("\"type\":\"grid\""));
        assertFalse(json.contains("\"type\":\"container\""));
        BufferedImage actual = TemplateRenderer.render(parser.parse(json), null);
        assertImagesEqual(expected, actual);
    }

    @Test
    public void testSampleTemplatesRender() throws Exception {
        Map<String, Object> data = new HashMap<>();
        data.put("title", "年度报告");
        PosterTemplate card = loadResource("templates/container-card.json");
        BufferedImage cardImage = TemplateRenderer.render(card, data);
        assertEquals(600, cardImage.getWidth());
        assertEquals(Color.WHITE.getRGB(), cardImage.getRGB(50, 60));
        assertEquals(Color.decode("#F5F7FA").getRGB(), cardImage.getRGB(10, 10));

        BufferedImage nested = TemplateRenderer.render(loadResource("templates/nested-flex.json"), null);
        assertTrue(containsColor(nested, Color.decode("#FF6B6B").getRGB()));
        assertTrue(containsColor(nested, Color.decode("#4ECDC4").getRGB()));

        BufferedImage grid = TemplateRenderer.render(loadResource("templates/grid-layout.json"), null);
        assertEquals(Color.decode("#FF6B6B").getRGB(), grid.getRGB(112, 100));

        BufferedImage zorder = TemplateRenderer.render(loadResource("templates/zorder-stack.json"), null);
        assertEquals(Color.decode("#FF6B6B").getRGB(), zorder.getRGB(150, 100));
        assertEquals(Color.decode("#4ECDC4").getRGB(), zorder.getRGB(280, 160));
        assertEquals(Color.decode("#4E7DF0").getRGB(), zorder.getRGB(280, 240));
    }

    @Test
    public void testDataBindingInNestedChild() {
        String json = "{\"version\":1,\"width\":200,\"height\":120,\"elements\":[{"
                + "\"type\":\"container\",\"width\":180,\"height\":100,\"padding\":10,\"color\":\"#FFFFFF\","
                + "\"children\":[{\"type\":\"text\",\"text\":\"你好 ${name}\",\"fontSize\":20}]}]}";
        Map<String, Object> data = new HashMap<>();
        data.put("name", "容器");

        EasyPoster poster = TemplateRenderer.toPoster(parser.parse(json), data);
        assertEquals("你好 容器", ((com.bytefuture.easy.poster.element.basic.TextElement)
                ((com.bytefuture.easy.poster.element.advance.ContainerElement<?>) poster.getElements().get(0))
                        .getChildren().get(0)).getTextSpans().get(0).getText());
    }

    private PosterTemplate loadResource(String path) throws Exception {
        InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream(path);
        assertTrue("resource not found: " + path, input != null);
        try {
            return parser.parse(input);
        } finally {
            input.close();
        }
    }

    private boolean containsColor(BufferedImage image, int rgb) {
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                if (image.getRGB(x, y) == rgb) {
                    return true;
                }
            }
        }
        return false;
    }

    private void assertImagesEqual(BufferedImage expected, BufferedImage actual) {
        assertEquals(expected.getWidth(), actual.getWidth());
        assertEquals(expected.getHeight(), actual.getHeight());
        for (int x = 0; x < expected.getWidth(); x++) {
            for (int y = 0; y < expected.getHeight(); y++) {
                assertEquals("pixel mismatch at " + x + "," + y,
                        expected.getRGB(x, y), actual.getRGB(x, y));
            }
        }
    }
}
