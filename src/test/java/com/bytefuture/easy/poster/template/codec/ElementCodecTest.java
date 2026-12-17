package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.basic.CircleElement;
import com.bytefuture.easy.poster.element.basic.ImageElement;
import com.bytefuture.easy.poster.element.basic.LineElement;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.special.FivePointedStarElement;
import com.bytefuture.easy.poster.element.special.QrCodeElement;
import com.bytefuture.easy.poster.element.special.RegularPolygonElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.geometry.RelativePosition;
import com.bytefuture.easy.poster.model.ArrowDirection;
import com.bytefuture.easy.poster.model.ClipShape;
import com.bytefuture.easy.poster.model.LineCap;
import com.bytefuture.easy.poster.model.LineStyle;
import com.bytefuture.easy.poster.model.TextAlign;
import com.bytefuture.easy.poster.options.Fit;
import com.bytefuture.easy.poster.options.PosterOptions;
import com.bytefuture.easy.poster.template.ElementNode;
import com.bytefuture.easy.poster.template.PosterTemplate;
import com.bytefuture.easy.poster.template.TemplateParser;
import com.bytefuture.easy.poster.template.TemplateRenderOptions;
import org.junit.Test;

import java.awt.Color;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 元素编解码功能测试
 *
 * @author biaoy
 * @since 0.3.0
 */
public class ElementCodecTest {

    private final TemplateParser parser = new TemplateParser();

    private final ElementRegistry registry = ElementRegistry.defaults();

    private final PosterOptions posterOptions = PosterOptions.builder().size(500, 500).build();

    @Test
    public void testDecodeText() {
        TextElement element = (TextElement) decode("{\"type\":\"text\",\"text\":\"Hello\","
                + "\"fontSize\":24,\"color\":\"#112233\",\"textAlign\":\"center\",\"position\":\"CENTER\"}");

        assertEquals("Hello", element.getTextSpans().get(0).getText());
        assertEquals(Integer.valueOf(24), element.getBlockStyle().getFontSize());
        assertEquals(new Color(0x11, 0x22, 0x33), element.getBlockStyle().getColor());
        assertEquals(TextAlign.CENTER, element.getBlockStyle().getTextAlign());
        assertTrue(element.getPosition() instanceof RelativePosition);
    }

    @Test
    public void testDecodeRichTextSpans() {
        TextElement element = (TextElement) decode("{\"type\":\"text\",\"spans\":["
                + "{\"text\":\"A\",\"color\":\"#FF0000\",\"fontSize\":12},{\"text\":\"B\"}]}");

        assertEquals(2, element.getTextSpans().size());
        assertEquals("A", element.getTextSpans().get(0).getText());
        assertEquals(new Color(0xFF, 0, 0), element.getTextSpans().get(0).getColor());
        assertEquals(Integer.valueOf(12), element.getTextSpans().get(0).getFontSize());
    }

    @Test
    public void testTextRequiresContent() {
        assertDecodeException("{\"type\":\"text\"}", "elements[0].text");
    }

    @Test
    public void testTextAndSpansMutuallyExclusive() {
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\",\"spans\":[{\"text\":\"B\"}]}",
                "elements[0]");
    }

    @Test
    public void testStrictUnknownField() {
        assertDecodeException("{\"type\":\"text\",\"text\":\"hi\",\"bogus\":1}",
                "elements[0].bogus");
    }

    @Test
    public void testLooseUnknownField() {
        TemplateRenderOptions options = TemplateRenderOptions.builder().strictKeys(false).build();
        TextElement element = (TextElement) decode("{\"type\":\"text\",\"text\":\"hi\",\"bogus\":1}",
                options);

        assertEquals("hi", element.getTextSpans().get(0).getText());
    }

    @Test
    public void testDecodeImage() {
        ImageElement element = (ImageElement) decode("{\"type\":\"image\",\"src\":\"classpath:logo.png\","
                + "\"width\":100,\"height\":80,\"clip\":{\"shape\":\"CIRCLE\"},"
                + "\"border\":{\"size\":3,\"color\":\"#FFFFFF\"}}");

        assertEquals(100, element.getWidth());
        assertEquals(80, element.getHeight());
        assertEquals(ClipShape.CIRCLE, element.getClipShape());
        assertEquals(3.0, element.getBorderSize(), 0.001);
        assertEquals(Color.WHITE, element.getBorderColor());
    }

    @Test
    public void testImageRequiresSrc() {
        assertDecodeException("{\"type\":\"image\",\"width\":100,\"height\":100}",
                "elements[0].src");
    }

    @Test
    public void testImageRequiresBothDimensions() {
        assertDecodeException("{\"type\":\"image\",\"src\":\"classpath:logo.png\",\"width\":100}",
                "elements[0]");
    }

    @Test
    public void testDecodeRectangle() {
        RectangleElement element = (RectangleElement) decode("{\"type\":\"rectangle\","
                + "\"width\":200,\"height\":100,\"arc\":12,"
                + "\"cornerRadius\":{\"topLeft\":0,\"topRight\":30,\"bottomRight\":0,\"bottomLeft\":30},"
                + "\"border\":{\"size\":2,\"color\":\"#00FF00\",\"style\":\"DASH\"}}");

        assertEquals(200, element.getWidth());
        assertEquals(100, element.getHeight());
        assertEquals(12.0, element.getArcWidth(), 0.001);
        assertEquals(30, element.getCornerRadius().getTopRight());
        assertEquals(2.0, element.getBorderSize(), 0.001);
        assertEquals(LineStyle.DASH, element.getBorderStyle());
    }

    @Test
    public void testDecodeCircleByRadius() {
        CircleElement element = (CircleElement) decode("{\"type\":\"circle\",\"radius\":50,"
                + "\"border\":{\"size\":4,\"color\":\"#FF0000\"}}");

        assertEquals(100, element.getWidth());
        assertEquals(100, element.getHeight());
        assertEquals(4.0, element.getBorderSize(), 0.001);
    }

    @Test
    public void testCircleRadiusAndSizeMutuallyExclusive() {
        assertDecodeException("{\"type\":\"circle\",\"radius\":50,\"width\":80,\"height\":80}",
                "elements[0]");
    }

    @Test
    public void testDecodeLine() {
        LineElement element = (LineElement) decode("{\"type\":\"line\","
                + "\"start\":{\"x\":10,\"y\":10},\"end\":{\"x\":100,\"y\":100},"
                + "\"borderSize\":4,\"lineStyle\":\"DASH\",\"lineCap\":\"round\","
                + "\"arrow\":{\"direction\":\"end\",\"size\":12},\"dashPattern\":[3,2]}");

        assertEquals(10, element.getStart().getX());
        assertEquals(100, element.getEnd().getY());
        assertEquals(4, element.getBorderSize());
        assertEquals(LineStyle.DASH, element.getLineStyle());
        assertEquals(LineCap.ROUND, element.getLineCap());
        assertEquals(ArrowDirection.END, element.getArrowDirection());
        assertEquals(12, element.getArrowSize());
        assertEquals(2, element.getDashPattern().length);
    }

    @Test
    public void testDecodePolyline() {
        LineElement element = (LineElement) decode("{\"type\":\"line\",\"points\":["
                + "{\"x\":0,\"y\":0},{\"x\":50,\"y\":50},{\"x\":100,\"y\":0}]}");

        assertEquals(3, element.getPoints().size());
    }

    @Test
    public void testDecodeImageDefaults() {
        ImageElement element = (ImageElement) decode("{\"type\":\"image\",\"src\":\"classpath:logo.png\"}");

        assertEquals(Fit.FILL, element.getFit());
        assertNull(element.getCornerRadius());
        assertNull(element.getFilter());
    }

    @Test
    public void testDecodeImageEnhancementFields() {
        ImageElement element = (ImageElement) decode("{\"type\":\"image\",\"src\":\"classpath:logo.png\","
                + "\"width\":120,\"height\":80,\"fit\":\"cover\","
                + "\"cornerRadius\":{\"topLeft\":20,\"topRight\":0,\"bottomRight\":10,\"bottomLeft\":0},"
                + "\"filter\":{\"blurRadius\":2,\"grayscale\":true,\"brightness\":0.1,\"contrast\":-0.2}}");

        assertEquals(Fit.COVER, element.getFit());
        assertEquals(20, element.getCornerRadius().getTopLeft());
        assertEquals(0, element.getCornerRadius().getTopRight());
        assertEquals(10, element.getCornerRadius().getBottomRight());
        assertEquals(0, element.getCornerRadius().getBottomLeft());
        assertEquals(2, element.getFilter().getBlurRadius());
        assertTrue(element.getFilter().isGrayscale());
        assertEquals(0.1F, element.getFilter().getBrightness(), 0.0001F);
        assertEquals(-0.2F, element.getFilter().getContrast(), 0.0001F);
    }

    @Test
    public void testDecodeImageInvalidFit() {
        assertDecodeException("{\"type\":\"image\",\"src\":\"classpath:logo.png\",\"fit\":\"STRETCH\"}",
                "elements[0].fit");
    }

    @Test
    public void testDecodeImageCornerRadiusValidation() {
        assertDecodeException("{\"type\":\"image\",\"src\":\"classpath:logo.png\",\"cornerRadius\":-5}",
                "elements[0].cornerRadius");
        assertDecodeException("{\"type\":\"image\",\"src\":\"classpath:logo.png\","
                + "\"cornerRadius\":{\"topLeft\":\"x\"}}", "elements[0].cornerRadius.topLeft");
        assertDecodeException("{\"type\":\"image\",\"src\":\"classpath:logo.png\","
                + "\"cornerRadius\":{\"bogus\":1}}", "elements[0].cornerRadius.bogus");
        assertDecodeException("{\"type\":\"image\",\"src\":\"classpath:logo.png\","
                + "\"cornerRadius\":\"bad\"}", "elements[0].cornerRadius");
    }

    @Test
    public void testDecodeImageCornerRadiusConflict() {
        assertDecodeException("{\"type\":\"image\",\"src\":\"classpath:logo.png\","
                + "\"cornerRadius\":8,\"clip\":{\"shape\":\"CIRCLE\"}}", "elements[0].cornerRadius");
        assertDecodeException("{\"type\":\"image\",\"src\":\"classpath:logo.png\","
                + "\"cornerRadius\":8,\"roundCorner\":4}", "elements[0].cornerRadius");
    }

    @Test
    public void testDecodeImageFilterValidation() {
        assertDecodeException("{\"type\":\"image\",\"src\":\"classpath:logo.png\",\"filter\":true}",
                "elements[0].filter");
        assertDecodeException("{\"type\":\"image\",\"src\":\"classpath:logo.png\","
                + "\"filter\":{\"bogus\":1}}", "elements[0].filter.bogus");
        assertDecodeException("{\"type\":\"image\",\"src\":\"classpath:logo.png\","
                + "\"filter\":{\"blurRadius\":51}}", "elements[0].filter.blurRadius");
        assertDecodeException("{\"type\":\"image\",\"src\":\"classpath:logo.png\","
                + "\"filter\":{\"grayscale\":\"yes\"}}", "elements[0].filter.grayscale");
        assertDecodeException("{\"type\":\"image\",\"src\":\"classpath:logo.png\","
                + "\"filter\":{\"brightness\":1.2}}", "elements[0].filter.brightness");
        assertDecodeException("{\"type\":\"image\",\"src\":\"classpath:logo.png\","
                + "\"filter\":{\"contrast\":\"x\"}}", "elements[0].filter.contrast");
    }

    @Test
    public void testDecodeQrCode() {
        QrCodeElement element = (QrCodeElement) decode("{\"type\":\"qrcode\","
                + "\"content\":\"https://example.com\",\"width\":120,\"height\":120}");

        assertEquals("https://example.com", element.getContent());
        assertEquals(120, element.getWidth());
    }

    @Test
    public void testQrCodeRequiresContent() {
        assertDecodeException("{\"type\":\"qrcode\",\"width\":100,\"height\":100}",
                "elements[0].content");
    }

    @Test
    public void testDecodeFivePointedStar() {
        FivePointedStarElement element = (FivePointedStarElement) decode(
                "{\"type\":\"fivePointedStar\",\"radius\":40,\"borderSize\":2}");

        assertEquals(80, element.getWidth());
        assertEquals(80, element.getHeight());
        assertEquals(2, element.getBorderSize());
    }

    @Test
    public void testDecodeRegularPolygon() {
        RegularPolygonElement element = (RegularPolygonElement) decode(
                "{\"type\":\"regularPolygon\",\"radius\":50,\"edges\":6}");

        assertEquals(100, element.getWidth());
        assertEquals(6, element.getEdges());
    }

    @Test
    public void testPolygonRequiresThreeEdges() {
        assertDecodeException("{\"type\":\"regularPolygon\",\"radius\":50,\"edges\":2}",
                "elements[0].edges");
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
        assertNotNull(element);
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
}
