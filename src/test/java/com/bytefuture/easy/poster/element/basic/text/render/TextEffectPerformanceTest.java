package com.bytefuture.easy.poster.element.basic.text.render;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.Shadow;
import com.bytefuture.easy.poster.model.TextStroke;
import org.junit.Test;

import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 文本阴影与描边性能基线测试
 * 记录重复渲染耗时，不设置机器相关的耗时断言
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextEffectPerformanceTest {

    private static final int WARMUP_TIMES = 5;
    private static final int RENDER_TIMES = 50;

    @Test
    public void testNoEffectPathSkipsOffscreenLayerAndMeasureBaseline() {
        TextEffectRenderer.resetOffscreenLayerCount();
        EasyPoster plain = createPoster(null, null);
        plain.asImage();
        assertEquals("plain text must not create offscreen layer", 0, TextEffectRenderer.getOffscreenLayerCount());

        long plainNanos = measure(plain);
        assertEquals("plain text must not create offscreen layer during repeated renders",
                0, TextEffectRenderer.getOffscreenLayerCount());

        TextEffectRenderer.resetOffscreenLayerCount();
        EasyPoster shadow = createPoster(Shadow.of("#66000000", 4, 6, 6), null);
        long shadowNanos = measure(shadow);
        assertTrue("shadow render should use offscreen layer",
                TextEffectRenderer.getOffscreenLayerCount() >= RENDER_TIMES);

        TextEffectRenderer.resetOffscreenLayerCount();
        EasyPoster shadowAndStroke = createPoster(Shadow.of("#66000000", 4, 6, 6), TextStroke.of("#FFFFFF", 3));
        long shadowStrokeNanos = measure(shadowAndStroke);
        assertTrue("shadow and stroke render should use offscreen layer",
                TextEffectRenderer.getOffscreenLayerCount() >= RENDER_TIMES);

        String report = String.format(
                "TextEffect performance baseline (%d renders, ms): plain=%.2f, shadow=%.2f, shadow+stroke=%.2f",
                RENDER_TIMES, plainNanos / 1_000_000.0, shadowNanos / 1_000_000.0,
                shadowStrokeNanos / 1_000_000.0);
        System.out.println(report);
        writeReport(report);
    }

    private long measure(EasyPoster poster) {
        for (int i = 0; i < WARMUP_TIMES; i++) {
            poster.asImage();
        }
        long start = System.nanoTime();
        for (int i = 0; i < RENDER_TIMES; i++) {
            poster.asImage();
        }
        return System.nanoTime() - start;
    }

    private EasyPoster createPoster(Shadow shadow, TextStroke stroke) {
        EasyPoster poster = new EasyPoster(750, 420);
        TextElement element = poster.addTextElement("性能基线测试文本\n第二行阴影描边\n第三行渐变与字间距")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 40))
                .setFontSize(40)
                .setLineHeight(56)
                .setLetterSpacing(2)
                .setPosition(AbsolutePosition.of(Point.of(60, 60)));
        if (shadow != null) {
            element.setShadow(shadow);
        }
        if (stroke != null) {
            element.setTextStroke(stroke);
        }
        return poster;
    }

    private void writeReport(String report) {
        File target = new File("target");
        if (!target.exists()) {
            target.mkdirs();
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(
                new File(target, "text-effect-performance.txt")))) {
            writer.println(report);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
