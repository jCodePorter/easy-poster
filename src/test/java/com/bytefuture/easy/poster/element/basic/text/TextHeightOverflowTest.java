package com.bytefuture.easy.poster.element.basic.text;

import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.basic.text.layout.TextLayoutResult;
import com.bytefuture.easy.poster.element.basic.text.layout.TextLine;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.element.basic.text.style.TextOverflow;
import org.junit.Test;

import java.awt.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * 文本框高度溢出处理测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextHeightOverflowTest {

    @Test
    public void testHeightLinesFloorAndEllipsis() {
        TextElement element = new TextElement("第一行\n第二行\n第三行\n第四行")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 20))
                .setLineHeight(30)
                .setWidth(200)
                .setHeight(100)
                .setTextOverflow(TextOverflow.ELLIPSIS)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));

        TextLayoutResult result = TextBoxLayoutTest.layout(element, 400, 400);

        assertEquals(3, result.getLines().size());
        assertEquals(90, result.getContentHeight());
        assertTrue(result.isOverflowed());
        String lastLineText = result.getLines().get(2).getText();
        assertTrue(lastLineText.endsWith("...") || lastLineText.endsWith("..") || lastLineText.endsWith("."));
    }

    @Test
    public void testMaxLinesAndHeightTakeSmaller() {
        TextElement element = new TextElement("A\nB\nC\nD\nE")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 20))
                .setLineHeight(30)
                .setWidth(200)
                .setHeight(150)
                .setMaxLines(2)
                .setTextOverflow(TextOverflow.CLIP)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));

        TextLayoutResult result = TextBoxLayoutTest.layout(element, 400, 400);

        assertEquals(2, result.getLines().size());
        assertEquals(60, result.getContentHeight());
        assertEquals(150, result.getHeight());
        assertTrue(result.isOverflowed());
        assertEquals("B", result.getLines().get(1).getText());
    }

    @Test
    public void testClipDropsLinesWithoutEllipsis() {
        TextElement element = new TextElement("第一行\n第二行\n第三行\n第四行")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 20))
                .setLineHeight(30)
                .setWidth(200)
                .setHeight(60)
                .setTextOverflow(TextOverflow.CLIP)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));

        TextLayoutResult result = TextBoxLayoutTest.layout(element, 400, 400);

        assertEquals(2, result.getLines().size());
        assertEquals("第二行", result.getLines().get(1).getText());
        assertTrue(result.isOverflowed());
        assertEquals(0, result.getClipHeight());
    }

    @Test
    public void testHeightSmallerThanLineHeightClips() {
        TextElement element = new TextElement("半行裁剪")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 24))
                .setLineHeight(40)
                .setWidth(200)
                .setHeight(20)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));

        TextLayoutResult result = TextBoxLayoutTest.layout(element, 400, 400);

        assertEquals(1, result.getLines().size());
        assertEquals(40, result.getContentHeight());
        assertEquals(20, result.getHeight());
        assertEquals(20, result.getClipHeight());
        assertTrue(result.isOverflowed());
    }

    @Test
    public void testLegacyMaxLinesWithoutBoxUnchanged() {
        TextElement element = new TextElement("一段会换行的长文本用于验证旧路径最大行数行为")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 20))
                .setLineHeight(30)
                .setMaxTextWidth(120)
                .setMaxLines(2)
                .setTextOverflow(TextOverflow.ELLIPSIS)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));

        TextLayoutResult result = TextBoxLayoutTest.layout(element, 400, 400);

        assertEquals(2, result.getLines().size());
        assertEquals(60, result.getHeight());
        assertEquals(60, result.getContentHeight());
        assertFalse(result.getLines().get(1).getSegments().isEmpty());
    }

    @Test
    public void testInlineHeightWithoutWidthStillLimitsByNewLines() {
        TextElement element = new TextElement("A\nB\nC")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 20))
                .setLineHeight(30)
                .setHeight(60)
                .setTextOverflow(TextOverflow.CLIP)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));

        TextLayoutResult result = TextBoxLayoutTest.layout(element, 400, 400);

        assertEquals(2, result.getLines().size());
        TextLine first = result.getLines().get(0);
        assertEquals("A", first.getText());
    }
}
