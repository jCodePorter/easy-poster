package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.basic.text.style.LineBreakStrategy;
import com.bytefuture.easy.poster.element.basic.text.style.TextBlockStyle;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.model.TextAlign;
import com.bytefuture.easy.poster.model.VerticalAlign;
import com.bytefuture.easy.poster.options.PosterOptions;
import com.bytefuture.easy.poster.template.ElementNode;
import com.bytefuture.easy.poster.template.PosterTemplate;
import com.bytefuture.easy.poster.template.TemplateParser;
import com.bytefuture.easy.poster.template.TemplateRenderOptions;
import org.junit.Test;

import java.awt.Color;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 文本元素模板编解码测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextCodecTest {

    private final TemplateParser parser = new TemplateParser();

    private final ElementRegistry registry = ElementRegistry.defaults();

    private final PosterOptions posterOptions = PosterOptions.builder().size(500, 500).build();

    @Test
    public void testDecodeEnhancedTextFields() {
        TextElement element = (TextElement) decode("{\"type\":\"text\",\"text\":\"增强文本\","
                + "\"width\":260,\"height\":120,\"verticalAlign\":\"CENTER\",\"textAlign\":\"CENTER\","
                + "\"lineHeight\":30,\"textOverflow\":\"ELLIPSIS\",\"fontSize\":24,"
                + "\"stroke\":{\"color\":\"#FFFFFF\",\"width\":3},"
                + "\"shadow\":{\"color\":\"#66000000\",\"offsetX\":3,\"offsetY\":4,\"blurRadius\":5},"
                + "\"autoFit\":{\"targetWidth\":220,\"targetHeight\":100,\"minFontSize\":12}}");
        TextBlockStyle style = element.getBlockStyle();

        assertEquals(Integer.valueOf(260), style.getWidth());
        assertEquals(Integer.valueOf(120), style.getHeight());
        assertEquals(VerticalAlign.CENTER, style.getVerticalAlign());
        assertEquals(TextAlign.CENTER, style.getTextAlign());
        assertEquals(Color.WHITE, style.getStroke().getColor());
        assertEquals(3, style.getStroke().getWidth());
        assertEquals(3, element.getShadow().getOffsetX());
        assertTrue(style.isAutoFitText());
        assertEquals(220, style.getAutoFitTargetWidth());
        assertEquals(Integer.valueOf(100), style.getAutoFitTargetHeight());
        assertEquals(12, style.getAutoFitMinFontSize());
    }

    @Test
    public void testLegacyAutoFitWithoutTargetHeight() {
        TextElement element = (TextElement) decode("{\"type\":\"text\",\"text\":\"旧自适应\","
                + "\"autoFit\":{\"targetWidth\":180,\"minFontSize\":14}}");
        TextBlockStyle style = element.getBlockStyle();

        assertTrue(style.isAutoFitText());
        assertEquals(180, style.getAutoFitTargetWidth());
        assertNull(style.getAutoFitTargetHeight());
        assertEquals(14, style.getAutoFitMinFontSize());
    }

    @Test
    public void testWidthHeightAndTargetHeightValidationPaths() {
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\",\"width\":0}",
                "elements[0].width");
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\",\"width\":\"10\"}",
                "elements[0].width");
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\",\"height\":-2}",
                "elements[0].height");
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\",\"height\":\"20\"}",
                "elements[0].height");
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\","
                        + "\"autoFit\":{\"targetWidth\":180,\"targetHeight\":0,\"minFontSize\":12}}",
                "elements[0].autoFit.targetHeight");
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\","
                        + "\"autoFit\":{\"targetWidth\":180,\"targetHeight\":\"20\",\"minFontSize\":12}}",
                "elements[0].autoFit.targetHeight");
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\","
                        + "\"autoFit\":{\"targetWidth\":180,\"targetHeight\":20}}",
                "elements[0].autoFit");
    }

    @Test
    public void testStrokeValidationPaths() {
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\",\"stroke\":\"#FFFFFF\"}",
                "elements[0].stroke");
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\",\"stroke\":{\"width\":3}}",
                "elements[0].stroke.color");
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\",\"stroke\":{\"color\":\"bad\",\"width\":3}}",
                "elements[0].stroke.color");
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\",\"stroke\":{\"color\":\"#FFFFFF\"}}",
                "elements[0].stroke.width");
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\",\"stroke\":{\"color\":\"#FFFFFF\",\"width\":\"3\"}}",
                "elements[0].stroke.width");
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\","
                        + "\"stroke\":{\"color\":\"#FFFFFF\",\"width\":0}}",
                "elements[0].stroke.width");
        assertDecodeException("{\"type\":\"text\",\"text\":\"A\","
                        + "\"stroke\":{\"color\":\"#FFFFFF\",\"width\":3,\"bogus\":1}}",
                "elements[0].stroke.bogus");
    }

    @Test
    public void testVerticalTextRejectsBoxAndTargetHeight() {
        assertDecodeException("{\"type\":\"text\",\"text\":\"竖排\",\"writingMode\":\"VERTICAL\","
                + "\"width\":120}", "elements[0].width");
        assertDecodeException("{\"type\":\"text\",\"text\":\"竖排\",\"writingMode\":\"VERTICAL\","
                + "\"height\":120}", "elements[0].height");
        assertDecodeException("{\"type\":\"text\",\"text\":\"竖排\",\"writingMode\":\"VERTICAL\","
                        + "\"autoFit\":{\"targetWidth\":120,\"targetHeight\":100,\"minFontSize\":12}}",
                "elements[0].autoFit.targetHeight");

        TextElement vertical = (TextElement) decode("{\"type\":\"text\",\"text\":\"竖排\","
                + "\"writingMode\":\"VERTICAL\",\"maxVerticalWidth\":150,"
                + "\"autoFit\":{\"targetWidth\":120,\"minFontSize\":12}}");
        assertEquals(150, vertical.getBlockStyle().getMaxVerticalWidth().intValue());
        assertNull(vertical.getBlockStyle().getAutoFitTargetHeight());
    }

    @Test
    public void testLineBreakStrategyDecodeAndDefault() {
        TextElement defaultElement = (TextElement) decode("{\"type\":\"text\",\"text\":\"默认断行\"}");
        assertEquals(LineBreakStrategy.GREEDY, defaultElement.getBlockStyle().getLineBreakStrategy());

        TextElement knuth = (TextElement) decode("{\"type\":\"text\",\"text\":\"优化断行\","
                + "\"lineBreakStrategy\":\"KNUTH_PLASS\"}");
        assertEquals(LineBreakStrategy.KNUTH_PLASS, knuth.getBlockStyle().getLineBreakStrategy());

        TextElement greedy = (TextElement) decode("{\"type\":\"text\",\"text\":\"贪心断行\","
                + "\"lineBreakStrategy\":\"GREEDY\"}");
        assertEquals(LineBreakStrategy.GREEDY, greedy.getBlockStyle().getLineBreakStrategy());

        assertDecodeException("{\"type\":\"text\",\"text\":\"非法\","
                        + "\"lineBreakStrategy\":\"UNKNOWN\"}",
                "elements[0].lineBreakStrategy");
    }

    @Test
    public void testLegacyTextTemplateAndStrictUnknownField() {
        TextElement legacy = (TextElement) decode("{\"type\":\"text\",\"text\":\"旧模板\","
                + "\"fontSize\":20,\"maxTextWidth\":140,\"lineHeight\":26}");
        assertNull(legacy.getBlockStyle().getWidth());
        assertNull(legacy.getBlockStyle().getHeight());
        assertNull(legacy.getBlockStyle().getStroke());
        assertNull(legacy.getBlockStyle().getAutoFitTargetHeight());
        assertTrue(legacy.getBlockStyle().getMaxTextWidth() > 0);

        assertDecodeException("{\"type\":\"text\",\"text\":\"A\",\"strokeWidth\":3}",
                "elements[0].strokeWidth");
    }

    private IElement decode(String elementJson) {
        PosterTemplate template = parser.parse("{\"width\":500,\"height\":500,\"elements\":["
                + elementJson + "]}");
        ElementNode node = template.getElements().get(0);
        DecodeContext context = new DecodeContext(posterOptions, TemplateRenderOptions.defaults(),
                registry, "elements[0]");
        return registry.decode(node, context);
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
