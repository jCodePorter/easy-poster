package com.bytefuture.easy.poster.element.basic.text;

import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.basic.text.layout.TextLayoutResult;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.VerticalAlign;
import org.junit.Test;

import java.awt.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * 横排文本框垂直对齐布局测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextVerticalAlignLayoutTest {

    @Test
    public void testVerticalOffsetsForSingleLine() {
        assertEquals(0, layout(VerticalAlign.TOP, 120, "A").getVerticalOffset());
        TextLayoutResult center = layout(VerticalAlign.CENTER, 120, "A");
        assertEquals(45, center.getVerticalOffset());
        assertEquals(center.getVerticalOffset() + center.getBaselineOffset(), center.getYOffset());
        assertEquals(90, layout(VerticalAlign.BOTTOM, 120, "A").getVerticalOffset());
    }

    @Test
    public void testVerticalOffsetUsesClampedContentHeight() {
        TextElement element = new TextElement("第一行\n第二行\n第三行\n第四行")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 20))
                .setLineHeight(30)
                .setWidth(120)
                .setHeight(100)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));

        TextLayoutResult result = TextBoxLayoutTest.layout(element, 300, 300);

        assertEquals(3, result.getLines().size());
        assertEquals(90, result.getContentHeight());
        assertEquals(5, result.getVerticalOffset());
        assertEquals(100, result.getHeight());
    }

    @Test
    public void testTopAlignMatchesBaselineOffset() {
        TextElement element = new TextElement("A")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 20))
                .setLineHeight(30)
                .setWidth(120)
                .setHeight(90)
                .setVerticalAlign(VerticalAlign.TOP)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));

        TextLayoutResult result = TextBoxLayoutTest.layout(element, 300, 300);

        assertEquals(0, result.getVerticalOffset());
        assertEquals(result.getBaselineOffset(), result.getYOffset());
    }

    @Test
    public void testVerticalTextRejectsBoxFields() {
        assertLayoutRejected(new TextElement("竖排").vertical().setWidth(100));
        assertLayoutRejected(new TextElement("竖排").vertical().setHeight(100));
        assertLayoutRejected(new TextElement("竖排").vertical().setAutoFitText(100, 100, 10));
    }

    @Test
    public void testVerticalTextWithoutNewFieldsStillWorks() {
        TextElement element = new TextElement("竖排")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 20))
                .setLineHeight(24)
                .vertical()
                .setVerticalAlign(VerticalAlign.CENTER)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));

        Object result = layoutRaw(element);
        assertEquals(com.bytefuture.easy.poster.element.basic.text.layout.VerticalTextLayoutResult.class,
                result.getClass());
    }

    private TextLayoutResult layout(VerticalAlign align, int height, String text) {
        TextElement element = new TextElement(text)
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 20))
                .setLineHeight(30)
                .setWidth(200)
                .setHeight(height)
                .setVerticalAlign(align)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));
        return TextBoxLayoutTest.layout(element, 300, 300);
    }

    private Object layoutRaw(TextElement element) {
        return new com.bytefuture.easy.poster.element.basic.text.pipeline.TextPipeline()
                .resolveLayout(element, element.getPosition(),
                        TextBoxLayoutTest.context(new com.bytefuture.easy.poster.EasyPoster(300, 300), 300, 300),
                        300, 300);
    }

    private void assertLayoutRejected(TextElement element) {
        try {
            layoutRaw(element);
            fail("expected PosterException");
        } catch (PosterException expected) {
            // expected
        }
    }

    private void assertPosterException(Runnable runnable) {
        try {
            runnable.run();
            fail("expected PosterException");
        } catch (PosterException expected) {
            // expected
        }
    }
}
