package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.advance.ContainerElement;
import com.bytefuture.easy.poster.element.advance.FlexContainer;
import com.bytefuture.easy.poster.element.advance.GridContainer;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.model.FlexDirection;
import com.bytefuture.easy.poster.model.ItemAlign;
import com.bytefuture.easy.poster.model.JustifyContent;
import com.bytefuture.easy.poster.model.LineStyle;
import com.bytefuture.easy.poster.options.PosterOptions;
import com.bytefuture.easy.poster.template.ElementNode;
import com.bytefuture.easy.poster.template.PosterTemplate;
import com.bytefuture.easy.poster.template.TemplateParser;
import com.bytefuture.easy.poster.template.TemplateRenderOptions;
import com.bytefuture.easy.poster.template.TemplateRenderer;
import com.bytefuture.easy.poster.template.serialize.PosterSerializer;
import org.junit.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 容器元素编解码功能测试
 *
 * @author biaoy
 * @since 0.4.0
 */
public class ContainerCodecTest {

    private final TemplateParser parser = new TemplateParser();

    private final ElementRegistry registry = ElementRegistry.defaults();

    private final PosterOptions posterOptions = PosterOptions.builder().size(500, 500).build();

    @Test
    public void testDecodeContainer() {
        ContainerElement<?> element = (ContainerElement<?>) decode("{\"type\":\"container\","
                + "\"id\":\"card\",\"zIndex\":3,\"width\":300,\"height\":200,"
                + "\"padding\":{\"left\":10,\"top\":20,\"right\":10,\"bottom\":20},"
                + "\"color\":\"#F5F7FA\",\"border\":{\"size\":2,\"color\":\"#000000\",\"style\":\"DASH\"},"
                + "\"cornerRadius\":12,\"clip\":true,"
                + "\"children\":[{\"type\":\"rectangle\",\"width\":50,\"height\":40,\"color\":\"#FF0000\"}]}");

        assertEquals(300, element.getWidth());
        assertEquals(200, element.getHeight());
        assertEquals("card", element.getId());
        assertEquals(3, element.getZIndex());
        assertEquals(10, element.getPadding().getMarginLeft());
        assertEquals(20, element.getPadding().getMarginTop());
        assertEquals(280, element.getContentWidth());
        assertEquals(160, element.getContentHeight());
        assertEquals(new Color(0xF5, 0xF7, 0xFA), element.getColor());
        assertEquals(2.0, element.getBorderSize(), 0.001);
        assertEquals(Color.BLACK, element.getBorderColor());
        assertEquals(LineStyle.DASH, element.getBorderStyle());
        assertEquals(12, element.getCornerRadius().getTopLeft());
        assertTrue(element.isClipContent());
        assertEquals(1, element.getChildren().size());
        RectangleElement child = (RectangleElement) element.getChildren().get(0);
        assertEquals(50, child.getWidth());
    }

    @Test
    public void testDecodeContainerDefaults() {
        ContainerElement<?> element = (ContainerElement<?>) decode(
                "{\"type\":\"container\",\"width\":120,\"height\":80}");

        assertEquals(0, element.getPadding().getMarginLeft());
        assertFalse(element.isClipContent());
        assertTrue(element.getChildren().isEmpty());
        assertEquals(null, element.getColor());
    }

    @Test
    public void testContainerPaddingFormats() {
        ContainerElement<?> scalar = (ContainerElement<?>) decode(
                "{\"type\":\"container\",\"width\":100,\"height\":100,\"padding\":8}");
        assertEquals(8, scalar.getPadding().getMarginRight());

        ContainerElement<?> array = (ContainerElement<?>) decode(
                "{\"type\":\"container\",\"width\":100,\"height\":100,\"padding\":[1,2,3,4]}");
        assertEquals(1, array.getPadding().getMarginLeft());
        assertEquals(2, array.getPadding().getMarginTop());
        assertEquals(3, array.getPadding().getMarginRight());
        assertEquals(4, array.getPadding().getMarginBottom());
    }

    @Test
    public void testContainerValidation() {
        assertDecodeException("{\"type\":\"container\",\"height\":100}", "elements[0].width");
        assertDecodeException("{\"type\":\"container\",\"width\":0,\"height\":100}", "elements[0].width");
        assertDecodeException("{\"type\":\"container\",\"width\":100,\"height\":100,\"padding\":-1}",
                "elements[0].padding");
        assertDecodeException("{\"type\":\"container\",\"width\":100,\"height\":100,\"padding\":60}",
                "elements[0].padding");
        assertDecodeException("{\"type\":\"container\",\"width\":100,\"height\":100,"
                + "\"border\":{\"size\":-1}}", "elements[0].border.size");
        assertDecodeException("{\"type\":\"container\",\"width\":100,\"height\":100,"
                + "\"children\":\"bad\"}", "elements[0].children");
    }

    @Test
    public void testNestedChildErrorPath() {
        assertDecodeException("{\"type\":\"container\",\"width\":200,\"height\":200,\"children\":["
                + "{\"type\":\"rectangle\",\"width\":20,\"height\":20},"
                + "{\"type\":\"text\",\"text\":\"hi\",\"bogus\":1}]}",
                "elements[0].children[1].bogus");
        assertDecodeException("{\"type\":\"container\",\"width\":200,\"height\":200,\"children\":["
                + "{\"type\":\"repeat\",\"element\":{\"type\":\"rectangle\",\"width\":10,\"height\":10}}]}",
                "elements[0].children[0].type");
    }

    @Test
    public void testDecodeFlex() {
        FlexContainer element = (FlexContainer) decode("{\"type\":\"flex\","
                + "\"width\":300,\"height\":100,\"direction\":\"column\",\"gap\":10,"
                + "\"justify\":\"space_between\",\"align\":\"CENTER\",\"wrap\":true}");

        assertEquals(FlexDirection.COLUMN, element.getDirection());
        assertEquals(10, element.getGap());
        assertEquals(JustifyContent.SPACE_BETWEEN, element.getJustifyContent());
        assertEquals(ItemAlign.CENTER, element.getAlignItems());
        assertTrue(element.isWrap());
    }

    @Test
    public void testDecodeFlexDefaults() {
        FlexContainer element = (FlexContainer) decode("{\"type\":\"flex\",\"width\":200,\"height\":80}");

        assertEquals(FlexDirection.ROW, element.getDirection());
        assertEquals(0, element.getGap());
        assertEquals(JustifyContent.START, element.getJustifyContent());
        assertEquals(ItemAlign.START, element.getAlignItems());
        assertFalse(element.isWrap());
    }

    @Test
    public void testFlexValidation() {
        assertDecodeException("{\"type\":\"flex\",\"width\":100,\"height\":100,\"gap\":-1}",
                "elements[0].gap");
        assertDecodeException("{\"type\":\"flex\",\"width\":100,\"height\":100,\"direction\":\"DIAGONAL\"}",
                "elements[0].direction");
        assertDecodeException("{\"type\":\"flex\",\"width\":100,\"height\":100,\"wrap\":\"yes\"}",
                "elements[0].wrap");
        assertDecodeException("{\"type\":\"flex\",\"width\":100,\"height\":100,\"align\":\"bad\"}",
                "elements[0].align");
        assertDecodeException("{\"type\":\"flex\",\"width\":100,\"height\":100,\"unknown\":1}",
                "elements[0].unknown");
    }

    @Test
    public void testDecodeGrid() {
        GridContainer columns = (GridContainer) decode("{\"type\":\"grid\","
                + "\"width\":300,\"height\":120,\"columns\":3,\"gap\":8,"
                + "\"horizontalAlign\":\"CENTER\",\"verticalAlign\":\"END\"}");
        assertEquals(Integer.valueOf(3), columns.getColumns());
        assertEquals(null, columns.getRows());
        assertEquals(8, columns.getGap());
        assertEquals(ItemAlign.CENTER, columns.getHorizontalAlign());
        assertEquals(ItemAlign.END, columns.getVerticalAlign());

        GridContainer cell = (GridContainer) decode("{\"type\":\"grid\","
                + "\"width\":300,\"height\":120,\"cellWidth\":60,\"cellHeight\":40}");
        assertEquals(Integer.valueOf(60), cell.getCellWidth());
        assertEquals(Integer.valueOf(40), cell.getCellHeight());
    }

    @Test
    public void testGridValidation() {
        assertDecodeException("{\"type\":\"grid\",\"width\":100,\"height\":100}",
                "elements[0].columns");
        assertDecodeException("{\"type\":\"grid\",\"width\":100,\"height\":100,\"columns\":2,\"rows\":2,"
                + "\"cellWidth\":20,\"cellHeight\":20}", "elements[0].columns");
        assertDecodeException("{\"type\":\"grid\",\"width\":100,\"height\":100,\"cellWidth\":20}",
                "elements[0].cellHeight");
        assertDecodeException("{\"type\":\"grid\",\"width\":100,\"height\":100,\"cellHeight\":20}",
                "elements[0].cellWidth");
        assertDecodeException("{\"type\":\"grid\",\"width\":100,\"height\":100,\"columns\":0}",
                "elements[0].columns");
        assertDecodeException("{\"type\":\"grid\",\"width\":100,\"height\":100,\"columns\":2,\"gap\":-2}",
                "elements[0].gap");
    }

    @Test
    public void testContainerRoundTrip() {
        String json = "{\"version\":1,\"width\":400,\"height\":300,"
                + "\"background\":{\"type\":\"solid\",\"color\":\"#FFFFFF\"},"
                + "\"elements\":[{"
                + "\"type\":\"flex\",\"id\":\"root\",\"zIndex\":2,\"width\":360,\"height\":240,"
                + "\"padding\":12,\"color\":\"#EEEEEE\",\"cornerRadius\":{\"topLeft\":8,\"topRight\":8,"
                + "\"bottomRight\":8,\"bottomLeft\":8},\"border\":{\"size\":2,\"color\":\"#333333\"},"
                + "\"direction\":\"ROW\",\"gap\":8,\"justify\":\"CENTER\",\"align\":\"CENTER\",\"wrap\":true,"
                + "\"position\":{\"mode\":\"absolute\",\"x\":20,\"y\":30},"
                + "\"children\":["
                + "{\"type\":\"rectangle\",\"width\":80,\"height\":60,\"color\":\"#FF0000\",\"zIndex\":2},"
                + "{\"type\":\"rectangle\",\"width\":80,\"height\":60,\"color\":\"#00FF00\",\"zIndex\":1},"
                + "{\"type\":\"grid\",\"width\":160,\"height\":80,\"padding\":4,\"columns\":2,"
                + "\"horizontalAlign\":\"CENTER\",\"verticalAlign\":\"CENTER\",\"children\":["
                + "{\"type\":\"rectangle\",\"width\":20,\"height\":20,\"color\":\"#0000FF\"},"
                + "{\"type\":\"container\",\"width\":30,\"height\":30,\"color\":\"#FF00FF\",\"clip\":true}"
                + "]}"
                + "]}]}";

        PosterTemplate template = parser.parse(json);
        EasyPoster poster = TemplateRenderer.toPoster(template, null);
        BufferedImage expected = poster.asImage();

        String exported = PosterSerializer.toJson(poster);
        assertTrue(exported.contains("\"type\":\"flex\""));
        assertTrue(exported.contains("\"type\":\"grid\""));
        assertTrue(exported.contains("\"type\":\"container\""));
        assertTrue(exported.contains("\"children\""));
        assertTrue(exported.contains("\"id\":\"root\""));
        assertTrue(exported.contains("\"zIndex\":2"));
        assertFalse(exported.contains("\"properties\""));

        BufferedImage actual = TemplateRenderer.render(parser.parse(exported), null);
        assertImagesEqual(expected, actual);
    }

    @Test
    public void testContainerDefaultsOmittedInExport() {
        EasyPoster poster = new EasyPoster(200, 200);
        poster.addElement(FlexContainer.of(100, 100));

        String json = PosterSerializer.toJson(poster);

        assertFalse(json.contains("\"direction\""));
        assertFalse(json.contains("\"gap\""));
        assertFalse(json.contains("\"justify\""));
        assertFalse(json.contains("\"align\""));
        assertFalse(json.contains("\"wrap\""));
        assertFalse(json.contains("\"clip\""));
        assertFalse(json.contains("\"padding\""));
        assertFalse(json.contains("\"zIndex\""));
    }

    private IElement decode(String elementJson) {
        return decode(elementJson, TemplateRenderOptions.defaults());
    }

    private IElement decode(String elementJson, TemplateRenderOptions options) {
        PosterTemplate template = parser.parse("{\"width\":500,\"height\":500,\"elements\":["
                + elementJson + "]}");
        ElementNode node = template.getElements().get(0);
        DecodeContext context = new DecodeContext(posterOptions, options, registry, "elements[0]");
        IElement element = registry.decode(node, context);
        assertTrue(element != null);
        return element;
    }

    private void assertDecodeException(String elementJson, String expectedPath) {
        try {
            decode(elementJson);
            fail("expected TemplateException");
        } catch (TemplateException e) {
            assertEquals(expectedPath, e.getPath());
        }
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
