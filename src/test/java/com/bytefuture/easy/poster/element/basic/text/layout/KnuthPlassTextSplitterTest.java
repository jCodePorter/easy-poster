package com.bytefuture.easy.poster.element.basic.text.layout;

import com.bytefuture.easy.poster.element.basic.text.style.ResolvedTextSpan;
import com.bytefuture.easy.poster.element.basic.text.style.ResolvedTextStyle;
import org.junit.Test;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Knuth-Plass 文本拆分器功能测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class KnuthPlassTextSplitterTest {

    private final KnuthPlassTextSplitter splitter = new KnuthPlassTextSplitter();

    private final TextSplitter greedySplitter = new TextSplitter();

    @Test
    public void testRespectsWidthLimitAndPreservesContent() {
        Graphics2D graphics = newGraphics();
        try {
            Font font = new Font(Font.DIALOG, Font.PLAIN, 20);
            int charWidth = graphics.getFontMetrics(font).stringWidth("甲");
            int widthLimit = charWidth * 6;
            String text = "甲乙丙丁戊己，庚辛壬癸子丑寅卯辰巳午未申酉戌亥";
            List<TextLine> lines = splitter.splitLines(graphics,
                    Collections.singletonList(span(text, font, Color.BLACK, 0)), widthLimit);

            assertTrue("expected multiple lines", lines.size() > 1);
            StringBuilder joined = new StringBuilder();
            for (TextLine line : lines) {
                assertFalse("line should not be empty", line.getText().isEmpty());
                assertTrue("line width must honor limit, actual=" + line.getWidth(),
                        line.getWidth() <= widthLimit);
                joined.append(line.getText());
            }
            assertEquals(text, joined.toString());
        } finally {
            graphics.dispose();
        }
    }

    @Test
    public void testAvoidsProhibitedLineStartAndLineEndPunctuation() {
        Graphics2D graphics = newGraphics();
        try {
            Font font = new Font(Font.DIALOG, Font.PLAIN, 20);
            int charWidth = graphics.getFontMetrics(font).stringWidth("甲");
            int widthLimit = charWidth * 6;

            String startText = "甲乙丙丁戊己，庚辛壬癸";
            List<TextLine> startLines = splitter.splitLines(graphics,
                    Collections.singletonList(span(startText, font, Color.BLACK, 0)), widthLimit);
            StringBuilder startJoined = new StringBuilder();
            for (TextLine line : startLines) {
                assertTrue("line width must honor limit", line.getWidth() <= widthLimit);
                assertFalse("line should not start with prohibited punctuation: " + line.getText(),
                        line.getText().startsWith("，"));
                startJoined.append(line.getText());
            }
            assertEquals(startText, startJoined.toString());

            List<TextLine> greedyLines = greedySplitter.splitLines(graphics,
                    Collections.singletonList(span(startText, font, Color.BLACK, 0)), widthLimit);
            boolean greedyOverflows = false;
            for (TextLine line : greedyLines) {
                if (line.getWidth() > widthLimit) {
                    greedyOverflows = true;
                }
            }
            assertTrue("greedy splitter is expected to overflow to keep comma off line start",
                    greedyOverflows);

            int endLimit = charWidth * 7;
            String endText = "甲乙丙丁戊己（庚辛壬癸）";
            List<TextLine> endLines = splitter.splitLines(graphics,
                    Collections.singletonList(span(endText, font, Color.BLACK, 0)), endLimit);
            StringBuilder endJoined = new StringBuilder();
            for (TextLine line : endLines) {
                assertTrue("line width must honor limit", line.getWidth() <= endLimit);
                assertFalse("line should not end with prohibited punctuation: " + line.getText(),
                        line.getText().endsWith("（"));
                endJoined.append(line.getText());
            }
            assertEquals(endText, endJoined.toString());
        } finally {
            graphics.dispose();
        }
    }

    @Test
    public void testExplicitNewlineAndUnlimitedWidthMatchGreedySplitter() {
        Graphics2D graphics = newGraphics();
        try {
            Font font = new Font(Font.DIALOG, Font.PLAIN, 20);
            int charWidth = graphics.getFontMetrics(font).stringWidth("甲");
            int widthLimit = charWidth * 4;
            List<String> samples = Arrays.asList("第一行\n第二行\n", "\n开头\n\n结尾", "单行文本", "  前后空白  ");

            for (String sample : samples) {
                List<ResolvedTextSpan> runs = Collections.singletonList(span(sample, font, Color.BLACK, 0));
                assertSameLineTexts(greedySplitter.splitLines(graphics, runs, widthLimit),
                        splitter.splitLines(graphics, runs, widthLimit));
                assertSameLineTexts(greedySplitter.splitLines(graphics, runs, 0),
                        splitter.splitLines(graphics, runs, 0));
            }
        } finally {
            graphics.dispose();
        }
    }

    @Test
    public void testMixedSpansAndOversizedTokenWithLetterSpacing() {
        Graphics2D graphics = newGraphics();
        try {
            Font font = new Font(Font.DIALOG, Font.PLAIN, 20);
            int charWidth = graphics.getFontMetrics(font).stringWidth("甲");
            int widthLimit = charWidth * 4;
            List<ResolvedTextSpan> runs = Arrays.asList(
                    span("easy-poster", font, Color.BLACK, 3),
                    span(" 中文混合排版测试", font, Color.RED, 0));
            List<TextLine> lines = splitter.splitLines(graphics, runs, widthLimit);

            assertTrue(lines.size() > 1);
            StringBuilder joined = new StringBuilder();
            for (TextLine line : lines) {
                assertTrue("line width must honor limit", line.getWidth() <= widthLimit);
                joined.append(line.getText());
            }
            assertEquals("easy-poster中文混合排版测试", joined.toString().replace(" ", ""));
            boolean hasRedStyle = false;
            for (TextLine line : lines) {
                for (TextLine.Segment segment : line.getSegments()) {
                    if (Color.RED.equals(segment.getStyle().getColor())) {
                        hasRedStyle = true;
                    }
                }
            }
            assertTrue("span style should be preserved", hasRedStyle);

            String longWord = "abcdefghijklmnopqrstuvwxyz";
            List<TextLine> wordLines = splitter.splitLines(graphics,
                    Collections.singletonList(span(longWord, font, Color.BLACK, 4)), charWidth * 3);
            StringBuilder wordJoined = new StringBuilder();
            for (TextLine line : wordLines) {
                assertTrue("split word line width must honor limit", line.getWidth() <= charWidth * 3);
                wordJoined.append(line.getText());
            }
            assertEquals(longWord, wordJoined.toString());
        } finally {
            graphics.dispose();
        }
    }

    @Test
    public void testFallbackToGreedyWhenDpHasNoFeasibleSolution() {
        Graphics2D graphics = newGraphics();
        try {
            Font font = new Font(Font.DIALOG, Font.BOLD, 40);
            List<ResolvedTextSpan> runs = Collections.singletonList(span("宽", font, Color.BLACK, 0));
            List<TextLine> expected = greedySplitter.splitLines(graphics, runs, 5);
            List<TextLine> actual = splitter.splitLines(graphics, runs, 5);

            assertSameLineTexts(expected, actual);
            assertEquals("宽", actual.get(0).getText());
        } finally {
            graphics.dispose();
        }
    }

    @Test
    public void testConcurrentSplitUsesWidthCacheSafely() throws Exception {
        final String text = "并发断行缓存测试，包含中文标点与 easy-poster 英文单词。\n第二段用于扩大缓存覆盖范围。";
        final Font font = new Font(Font.DIALOG, Font.PLAIN, 18);
        ExecutorService executor = Executors.newFixedThreadPool(8);
        try {
            List<Callable<String>> tasks = new ArrayList<>();
            for (int i = 0; i < 64; i++) {
                tasks.add(new Callable<String>() {
                    @Override
                    public String call() {
                        Graphics2D graphics = newGraphics();
                        try {
                            List<TextLine> lines = splitter.splitLines(graphics, Arrays.asList(
                                    span(text, font, Color.BLACK, 2),
                                    span("附加片段 abcdef", font, Color.BLUE, 1)), 120);
                            assertFalse(lines.isEmpty());
                            StringBuilder builder = new StringBuilder();
                            for (TextLine line : lines) {
                                assertTrue("line width must honor limit", line.getWidth() <= 120);
                                builder.append(line.getText());
                            }
                            return builder.toString();
                        } finally {
                            graphics.dispose();
                        }
                    }
                });
            }
            List<Future<String>> futures = executor.invokeAll(tasks);
            String first = futures.get(0).get();
            for (Future<String> future : futures) {
                assertEquals(first, future.get());
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private void assertSameLineTexts(List<TextLine> expected, List<TextLine> actual) {
        assertEquals("line count mismatch", expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) {
            assertEquals("line text mismatch at " + i, expected.get(i).getText(), actual.get(i).getText());
            assertEquals("line width mismatch at " + i, expected.get(i).getWidth(), actual.get(i).getWidth());
        }
    }

    private ResolvedTextSpan span(String text, Font font, Color color, int letterSpacing) {
        ResolvedTextStyle style = new ResolvedTextStyle(font, color, false, false, false,
                letterSpacing, null, 0, 0);
        return new ResolvedTextSpan(text, style);
    }

    private Graphics2D newGraphics() {
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
        return image.createGraphics();
    }
}
