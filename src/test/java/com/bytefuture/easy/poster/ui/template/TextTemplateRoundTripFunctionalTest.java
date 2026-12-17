package com.bytefuture.easy.poster.ui.template;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.basic.text.style.TextOverflow;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.Shadow;
import com.bytefuture.easy.poster.model.TextAlign;
import com.bytefuture.easy.poster.model.VerticalAlign;
import com.bytefuture.easy.poster.options.Backgrounds;
import com.bytefuture.easy.poster.options.PosterOptions;
import com.bytefuture.easy.poster.template.PosterTemplate;
import com.bytefuture.easy.poster.template.TemplateParser;
import com.bytefuture.easy.poster.template.TemplateRenderer;
import org.junit.Test;

import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 文本增强模板往返功能测试与 UI 输出测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextTemplateRoundTripFunctionalTest {

    @Test
    public void testEnhancedTextTemplateMatchesDirectConstruction() throws Exception {
        String json = "{\"version\":1,\"width\":560,\"height\":320,"
                + "\"background\":{\"type\":\"solid\",\"color\":\"#F5F7FA\"},\"elements\":["
                + "{\"type\":\"text\",\"text\":\"${title}\",\"fontName\":\"Dialog\",\"fontStyle\":1,"
                + "\"fontSize\":26,\"lineHeight\":32,\"width\":280,\"height\":110,"
                + "\"verticalAlign\":\"CENTER\",\"textAlign\":\"CENTER\",\"textOverflow\":\"ELLIPSIS\","
                + "\"color\":\"#1F2D3D\",\"stroke\":{\"color\":\"#FFFFFF\",\"width\":3},"
                + "\"shadow\":{\"color\":\"#66000000\",\"offsetX\":3,\"offsetY\":4,\"blurRadius\":5},"
                + "\"position\":{\"mode\":\"absolute\",\"x\":20,\"y\":20}},"
                + "{\"type\":\"text\",\"text\":\"宽高自适应多行文本内容\",\"fontName\":\"Dialog\","
                + "\"fontStyle\":1,\"fontSize\":34,\"lineHeight\":38,\"textAlign\":\"CENTER\","
                + "\"color\":\"#1E3A8A\",\"autoFit\":{\"targetWidth\":200,\"targetHeight\":110,"
                + "\"minFontSize\":12},\"position\":{\"mode\":\"absolute\",\"x\":320,\"y\":20}},"
                + "{\"type\":\"text\",\"text\":\"高度溢出省略文本内容需要被裁切显示\",\"fontName\":\"Dialog\","
                + "\"fontSize\":24,\"lineHeight\":32,\"width\":280,\"height\":72,"
                + "\"textOverflow\":\"ELLIPSIS\",\"color\":\"#B91C1C\","
                + "\"position\":{\"mode\":\"absolute\",\"x\":20,\"y\":170}}]}";
        Map<String, Object> data = new HashMap<>();
        data.put("title", "模板增强文本");
        PosterTemplate template = new TemplateParser().parse(json);
        EasyPoster fromTemplate = TemplateRenderer.toPoster(template, data);
        BufferedImage expected = fromTemplate.asImage();

        EasyPoster direct = new EasyPoster(PosterOptions.builder()
                .size(560, 320)
                .background(Backgrounds.solid(new Color(0xF5, 0xF7, 0xFA)))
                .build());
        direct.addElement(new TextElement("模板增强文本")
                .setFontName("Dialog")
                .setFontStyle(Font.BOLD)
                .setFontSize(26)
                .setLineHeight(32)
                .setWidth(280)
                .setHeight(110)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setTextAlign(TextAlign.CENTER)
                .setTextOverflow(TextOverflow.ELLIPSIS)
                .setColor("#1F2D3D")
                .setTextStroke("#FFFFFF", 3)
                .setShadow(Shadow.of("#66000000", 3, 4, 5))
                .setPosition(AbsolutePosition.of(Point.of(20, 20))));
        direct.addElement(new TextElement("宽高自适应多行文本内容")
                .setFontName("Dialog")
                .setFontStyle(Font.BOLD)
                .setFontSize(34)
                .setLineHeight(38)
                .setTextAlign(TextAlign.CENTER)
                .setColor("#1E3A8A")
                .setAutoFitText(200, 110, 12)
                .setPosition(AbsolutePosition.of(Point.of(320, 20))));
        direct.addElement(new TextElement("高度溢出省略文本内容需要被裁切显示")
                .setFontName("Dialog")
                .setFontSize(24)
                .setLineHeight(32)
                .setWidth(280)
                .setHeight(72)
                .setTextOverflow(TextOverflow.ELLIPSIS)
                .setColor("#B91C1C")
                .setPosition(AbsolutePosition.of(Point.of(20, 170))));
        BufferedImage actual = direct.asImage();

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
    public void testTextEnhanceTemplateResourceOutput() throws Exception {
        File templateFile = new File("src/test/resources/templates/text-enhance.json");
        assertTrue(templateFile.exists());
        PosterTemplate template;
        try (InputStream inputStream = new FileInputStream(templateFile)) {
            template = new TemplateParser().parse(inputStream);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("title", "0.4.1 文本增强");
        EasyPoster poster = TemplateRenderer.toPoster(template, data);
        BufferedImage image = poster.asImage();

        assertEquals(720, image.getWidth());
        assertEquals(520, image.getHeight());
        assertTrue("rendered template should contain non-background pixels",
                nonBackgroundCount(image, 0xF5F7FA) > 2000);

        new File("output/text").mkdirs();
        File output = new File("output/text/text_template_enhance.png");
        poster.asFile("png", output.getPath());
        assertTrue(output.exists());
        assertTrue(output.length() > 0);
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
