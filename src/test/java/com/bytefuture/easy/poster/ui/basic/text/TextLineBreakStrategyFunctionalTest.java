package com.bytefuture.easy.poster.ui.basic.text;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.basic.text.style.LineBreakStrategy;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.options.Backgrounds;
import com.bytefuture.easy.poster.options.PosterOptions;
import com.bytefuture.easy.poster.template.PosterTemplate;
import com.bytefuture.easy.poster.template.TemplateParser;
import com.bytefuture.easy.poster.template.TemplateRenderer;
import org.junit.Test;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * 断行策略切换功能测试与 UI 对比输出测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextLineBreakStrategyFunctionalTest {

    private static final String SAMPLE_TEXT =
            "甲乙丙丁戊己，庚辛壬癸子丑寅卯辰巳午未申酉戌亥，断行策略对比测试文本。";

    @Test
    public void testDefaultStrategyMatchesGreedyAndKnuthPlassChangesLayout() {
        int width = lineWidth();

        EasyPoster defaultPoster = createPoster(null, width, SAMPLE_TEXT, 360, 360);
        EasyPoster greedyPoster = createPoster(LineBreakStrategy.GREEDY, width, SAMPLE_TEXT, 360, 360);
        EasyPoster knuthPoster = createPoster(LineBreakStrategy.KNUTH_PLASS, width, SAMPLE_TEXT, 360, 360);

        BufferedImage defaultImage = defaultPoster.asImage();
        BufferedImage greedyImage = greedyPoster.asImage();
        BufferedImage knuthImage = knuthPoster.asImage();

        assertTrue("default strategy must keep greedy pixels unchanged",
                imagesEqual(defaultImage, greedyImage));
        assertFalse("KNUTH_PLASS should produce a different line layout from GREEDY",
                imagesEqual(greedyImage, knuthImage));
        assertTrue(diffPixels(greedyImage, knuthImage) > 20);
    }

    @Test
    public void testTemplateKnuthPlassMatchesDirectConstruction() {
        int width = lineWidth();
        String json = "{\"version\":1,\"width\":360,\"height\":360,"
                + "\"background\":{\"type\":\"solid\",\"color\":\"#FFFFFF\"},\"elements\":["
                + "{\"type\":\"text\",\"text\":\"" + SAMPLE_TEXT + "\",\"fontName\":\"Dialog\","
                + "\"fontStyle\":0,\"fontSize\":22,\"lineHeight\":34,\"width\":" + width + ","
                + "\"lineBreakStrategy\":\"KNUTH_PLASS\",\"color\":\"#111827\","
                + "\"position\":{\"mode\":\"absolute\",\"x\":20,\"y\":20}}]}";
        PosterTemplate template = new TemplateParser().parse(json);
        EasyPoster fromTemplate = TemplateRenderer.toPoster(template, null);
        BufferedImage expected = fromTemplate.asImage();

        EasyPoster direct = new EasyPoster(PosterOptions.builder()
                .size(360, 360)
                .background(Backgrounds.solid(Color.WHITE))
                .build());
        direct.addElement(new TextElement(SAMPLE_TEXT)
                .setFontName("Dialog")
                .setFontStyle(Font.PLAIN)
                .setFontSize(22)
                .setLineHeight(34)
                .setWidth(width)
                .setLineBreakStrategy(LineBreakStrategy.KNUTH_PLASS)
                .setColor("#111827")
                .setPosition(AbsolutePosition.of(Point.of(20, 20))));
        BufferedImage actual = direct.asImage();

        assertTrue("template KNUTH_PLASS should match direct element construction",
                imagesEqual(expected, actual));
    }

    @Test
    public void testLineBreakCompareSampleOutput() {
        int width = lineWidth();
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(760, 420)
                .background(Backgrounds.solid(new Color(0xF8, 0xFA, 0xFC)))
                .build());
        poster.addTextElement("GREEDY（默认）")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 22))
                .setFontSize(22)
                .setColor("#334155")
                .setPosition(AbsolutePosition.of(Point.of(30, 30)));
        poster.addTextElement(SAMPLE_TEXT)
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 22))
                .setFontSize(22)
                .setLineHeight(34)
                .setWidth(width)
                .setLineBreakStrategy(LineBreakStrategy.GREEDY)
                .setColor("#111827")
                .setPosition(AbsolutePosition.of(Point.of(30, 82)));

        poster.addTextElement("KNUTH_PLASS")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 22))
                .setFontSize(22)
                .setColor("#1D4ED8")
                .setPosition(AbsolutePosition.of(Point.of(390, 30)));
        poster.addTextElement(SAMPLE_TEXT)
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 22))
                .setFontSize(22)
                .setLineHeight(34)
                .setWidth(width)
                .setLineBreakStrategy(LineBreakStrategy.KNUTH_PLASS)
                .setColor("#111827")
                .setPosition(AbsolutePosition.of(Point.of(390, 82)));

        BufferedImage image = poster.asImage();
        assertEquals(760, image.getWidth());
        assertEquals(420, image.getHeight());
        assertTrue("compare sample should contain rendered text", nonBackgroundCount(image, 0xF8FAFC) > 1500);

        new File("output/text").mkdirs();
        File output = new File("output/text/text_line_break_compare.png");
        poster.asFile("png", output.getPath());
        assertTrue(output.exists());
        assertTrue(output.length() > 0);
    }

    private EasyPoster createPoster(LineBreakStrategy strategy, int width, String text,
                                    int posterWidth, int posterHeight) {
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(posterWidth, posterHeight)
                .background(Backgrounds.solid(Color.WHITE))
                .build());
        TextElement element = poster.addTextElement(text)
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 22))
                .setFontSize(22)
                .setLineHeight(34)
                .setWidth(width)
                .setColor("#111827")
                .setPosition(AbsolutePosition.of(Point.of(20, 20)));
        if (strategy != null) {
            element.setLineBreakStrategy(strategy);
        }
        return poster;
    }

    private int lineWidth() {
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            Font font = new Font(Font.DIALOG, Font.PLAIN, 22);
            return graphics.getFontMetrics(font).stringWidth("甲") * 6;
        } finally {
            graphics.dispose();
        }
    }

    private boolean imagesEqual(BufferedImage left, BufferedImage right) {
        if (left.getWidth() != right.getWidth() || left.getHeight() != right.getHeight()) {
            return false;
        }
        for (int y = 0; y < left.getHeight(); y++) {
            for (int x = 0; x < left.getWidth(); x++) {
                if (left.getRGB(x, y) != right.getRGB(x, y)) {
                    return false;
                }
            }
        }
        return true;
    }

    private int diffPixels(BufferedImage left, BufferedImage right) {
        int count = 0;
        for (int y = 0; y < left.getHeight(); y++) {
            for (int x = 0; x < left.getWidth(); x++) {
                if (left.getRGB(x, y) != right.getRGB(x, y)) {
                    count++;
                }
            }
        }
        return count;
    }

    private int nonBackgroundCount(BufferedImage image, int backgroundRgb) {
        int count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) & 0xFFFFFF) != backgroundRgb) {
                    count++;
                }
            }
        }
        return count;
    }
}
