package com.bytefuture.easy.poster.element.basic.text;

import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.basic.text.layout.TextLayoutResult;
import com.bytefuture.easy.poster.element.basic.text.layout.TextLine;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.TextSpan;
import com.bytefuture.easy.poster.element.basic.text.style.TextOverflow;
import org.junit.Test;

import java.awt.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 多行自适应字号搜索测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextAutoFitterTest {

    @Test
    public void testMultiLineAutoFitWithinTarget() {
        TextElement element = new TextElement("三行文本自动缩放后填满文本框")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 64))
                .setLineHeight(64)
                .setAutoFitText(220, 150, 12)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));

        TextLayoutResult result = TextBoxLayoutTest.layout(element, 400, 400);

        assertEquals(220, result.getWidth());
        assertEquals(150, result.getHeight());
        assertTrue(result.getAppliedFontSize() >= 12);
        assertTrue(result.getAppliedFontSize() < 64);
        assertTrue(result.getContentHeight() <= 150);
        assertTrue(result.getLines().size() >= 2);
        for (TextLine line : result.getLines()) {
            assertTrue(line.getWidth() <= 220);
        }
    }

    @Test
    public void testRepeatedResolveDoesNotMutateBlockStyle() {
        TextElement element = new TextElement("重复解析不应修改元素字体样式")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 48))
                .setFontSize(48)
                .setLineHeight(48)
                .setAutoFitText(200, 120, 10)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));

        TextLayoutResult first = TextBoxLayoutTest.layout(element, 400, 400);
        TextLayoutResult second = TextBoxLayoutTest.layout(element, 400, 400);

        assertEquals(Integer.valueOf(48), element.getBlockStyle().getFontSize());
        assertEquals(first.getAppliedFontSize(), second.getAppliedFontSize());
    }

    @Test
    public void testMultiSpanProportionalScaling() {
        TextSpan large = TextSpan.of("AAAA").setFontSize(40);
        TextSpan small = TextSpan.of("BBBB").setFontSize(20);
        TextElement element = new TextElement(large, small)
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 40))
                .setLineHeight(44)
                .setWidth(120)
                .setHeight(120)
                .setAutoFitText(180, 120, 8)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));

        TextLayoutResult result = TextBoxLayoutTest.layout(element, 400, 400);

        int largeSize = 0;
        int smallSize = 0;
        for (TextLine line : result.getLines()) {
            for (TextLine.Segment segment : line.getSegments()) {
                if (segment.getText().contains("A")) {
                    largeSize = segment.getStyle().getFont().getSize();
                }
                if (segment.getText().contains("B")) {
                    smallSize = segment.getStyle().getFont().getSize();
                }
            }
        }
        assertTrue(largeSize > 0);
        assertTrue(smallSize > 0);
        assertTrue(largeSize > smallSize);
        assertEquals(largeSize, Math.max(1, Math.round(40 * (double) result.getAppliedFontSize() / 40)));
        assertEquals(smallSize, Math.max(1, Math.round(20 * (double) result.getAppliedFontSize() / 40)));
    }

    @Test
    public void testExplicitLineHeightIsNotScaled() {
        TextElement element = new TextElement("行高保持绝对像素值不随字号缩放")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 44))
                .setLineHeight(50)
                .setAutoFitText(180, 100, 10)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));

        TextLayoutResult result = TextBoxLayoutTest.layout(element, 400, 400);

        assertEquals(50, result.getLineHeight());
        assertTrue(result.getContentHeight() <= 100);
        assertTrue(result.getLines().size() <= 2);
    }

    @Test
    public void testFallbackToMinFontAndTruncate() {
        TextElement element = new TextElement("最小字号仍然超出目标框时的一段非常非常长的文本内容")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 32))
                .setLineHeight(30)
                .setAutoFitText(140, 60, 32)
                .setTextOverflow(TextOverflow.CLIP)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));

        TextLayoutResult result = TextBoxLayoutTest.layout(element, 400, 400);

        assertEquals(32, result.getAppliedFontSize());
        assertTrue(result.isOverflowed());
        assertTrue(result.getLines().size() <= 2);
        assertEquals(60, result.getHeight());
    }
}
