package com.bytefuture.easy.poster.ui.basic.text;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.font.FontRegistry;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Direction;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.geometry.RelativePosition;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 字体目录加载与回退链功能测试及 UI 输出测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextFontLoadingFunctionalTest {

    private static final String FONT_DIR = "src/test/resources/fonts";

    @Before
    public void setUp() {
        FontRegistry.clear();
    }

    @After
    public void tearDown() {
        FontRegistry.clear();
    }

    @Test
    public void testFallbackFontAndDifferentLoadedFonts() {
        EasyPoster fallbackPoster = new EasyPoster(720, 190);
        fallbackPoster.getConfig().setFontDir(FONT_DIR);
        fallbackPoster.getConfig().setFontFallback(Collections.singletonList("EasyPoster Test Block"));
        fallbackPoster.addTextElement("字体测试回退 ABC 123")
                .setFontName("MissingFont")
                .setFontSize(52)
                .setPosition(AbsolutePosition.of(Point.of(40, 120)));
        BufferedImage fallbackImage = fallbackPoster.asImage();
        assertTrue("fallback text should render pixels", nonWhiteCount(fallbackImage) > 500);

        EasyPoster directPoster = new EasyPoster(720, 190);
        directPoster.getConfig().setFontDir(FONT_DIR);
        directPoster.addTextElement("字体测试回退 ABC 123")
                .setFontName("EasyPoster Test Block")
                .setFontSize(52)
                .setPosition(AbsolutePosition.of(Point.of(40, 120)));
        BufferedImage directImage = directPoster.asImage();
        assertTrue("missing font should resolve to configured fallback font",
                imagesEqual(fallbackImage, directImage));

        EasyPoster sansPoster = new EasyPoster(720, 190);
        sansPoster.getConfig().setFontDir(FONT_DIR);
        sansPoster.addTextElement("字体测试回退 ABC 123")
                .setFontName("EasyPoster Test Sans")
                .setFontSize(52)
                .setPosition(AbsolutePosition.of(Point.of(40, 120)));
        BufferedImage sansImage = sansPoster.asImage();
        assertTrue("sans font should render pixels", nonWhiteCount(sansImage) > 500);
        assertFalse("different loaded fonts should produce different glyph pixels",
                imagesEqual(fallbackImage, sansImage));
    }

    @Test
    public void testCorruptFontSkippedAndBadDirectoryThrows() throws IOException {
        Path tempDir = Files.createTempDirectory("easy-poster-bad-fonts");
        try {
            Files.copy(Paths.get(FONT_DIR, "EasyPosterTestSans.ttf"), tempDir.resolve("valid.ttf"));
            Files.write(tempDir.resolve("broken.ttf"), "broken-font-data".getBytes(StandardCharsets.UTF_8));

            EasyPoster poster = new EasyPoster(520, 150);
            poster.getConfig().setFontDir(tempDir.toString());
            poster.getConfig().setFontFallback(Collections.singletonList("valid"));
            poster.addTextElement("字体测试")
                    .setFontName("BrokenOrMissing")
                    .setFontSize(44)
                    .setPosition(AbsolutePosition.of(Point.of(40, 100)));
            BufferedImage image = poster.asImage();
            assertTrue("valid font should render even when corrupt font exists", nonWhiteCount(image) > 300);

            EasyPoster direct = new EasyPoster(520, 150);
            direct.getConfig().setFontDir(tempDir.toString());
            direct.addTextElement("字体测试")
                    .setFontName("EasyPoster Test Sans")
                    .setFontSize(44)
                    .setPosition(AbsolutePosition.of(Point.of(40, 100)));
            assertTrue("filename alias should resolve to loaded valid font",
                    imagesEqual(image, direct.asImage()));
        } finally {
            deleteRecursively(tempDir.toFile());
        }

        String missingDir = "target/no_such_font_dir_functional";
        EasyPoster invalid = new EasyPoster(200, 100);
        invalid.getConfig().setFontDir(missingDir);
        invalid.addTextElement("字体").setFontSize(24);
        try {
            invalid.asImage();
            fail("invalid fontDir should throw at render time");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains(missingDir));
        }
    }

    @Test
    public void testChartTitleUsesFallbackFont() {
        EasyPoster fallbackChart = createChartPoster();
        fallbackChart.getConfig().setFontDir(FONT_DIR);
        fallbackChart.getConfig().setFontName("MissingChartFont");
        fallbackChart.getConfig().setFontFallback(Arrays.asList("MissingToo", "EasyPoster Test Block"));
        BufferedImage fallbackImage = fallbackChart.asImage();
        assertTrue("chart with fallback font should render", nonWhiteCount(fallbackImage) > 1000);

        EasyPoster directChart = createChartPoster();
        directChart.getConfig().setFontDir(FONT_DIR);
        directChart.getConfig().setFontName("EasyPoster Test Block");
        BufferedImage directImage = directChart.asImage();
        assertTrue("chart fallback should resolve to same font as direct config",
                imagesEqual(fallbackImage, directImage));
        writeOutput(fallbackChart, "output/text/text_font_loading_chart.png");
    }

    @Test
    public void testFontLoadingShowcaseAndAutoFitWithLoadedFont() {
        EasyPoster poster = new EasyPoster(780, 380);
        poster.getConfig().setFontDir(FONT_DIR);
        poster.getConfig().setFontFallback(Arrays.asList("MissingFallback", "EasyPoster Test Block"));
        poster.addTextElement("Loaded: Sans ABC 123")
                .setFontName("EasyPoster Test Sans")
                .setFontSize(42)
                .setPosition(AbsolutePosition.of(Point.of(40, 80)));
        poster.addTextElement("Fallback: Block XYZ")
                .setFontName("MissingFont")
                .setFontSize(42)
                .setPosition(AbsolutePosition.of(Point.of(40, 190)));
        poster.addTextElement("Block AutoFit: Fit 0123456789")
                .setFontName("EasyPoster Test Block")
                .setFontSize(42)
                .setAutoFitText(520, 10)
                .setPosition(AbsolutePosition.of(Point.of(40, 300)));

        BufferedImage image = poster.asImage();
        assertTrue(nonWhiteCount(image, 0, 20, 780, 100) > 200);
        assertTrue(nonWhiteCount(image, 0, 130, 780, 210) > 200);
        assertTrue(nonWhiteCount(image, 0, 240, 780, 340) > 200);
        writeOutput(poster, "output/text/text_font_loading.png");
        assertEquals(780, image.getWidth());
    }

    private EasyPoster createChartPoster() {
        EasyPoster poster = new EasyPoster(640, 420);
        poster.addBarChartElement(560, 340)
                .setTitle("Fallback Chart")
                .setBackgroundColor(new Color(248, 250, 252))
                .setAxisColor(new Color(82, 89, 104))
                .setGridColor(new Color(225, 230, 238))
                .setLabelColor(new Color(70, 77, 92))
                .setValueLabelColor(new Color(45, 52, 64))
                .setCategories(Arrays.asList("A", "B"))
                .addSeries("Series1", Arrays.asList(128, 156), new Color(59, 130, 246))
                .addSeries("Series2", Arrays.asList(96, 118), new Color(16, 185, 129))
                .setPosition(RelativePosition.of(Direction.CENTER));
        return poster;
    }

    private int nonWhiteCount(BufferedImage image) {
        return nonWhiteCount(image, 0, 0, image.getWidth(), image.getHeight());
    }

    private int nonWhiteCount(BufferedImage image, int x1, int y1, int x2, int y2) {
        int count = 0;
        for (int y = Math.max(0, y1); y < Math.min(image.getHeight(), y2); y++) {
            for (int x = Math.max(0, x1); x < Math.min(image.getWidth(), x2); x++) {
                int rgb = image.getRGB(x, y) & 0xFFFFFF;
                if (rgb != 0xFFFFFF) {
                    count++;
                }
            }
        }
        return count;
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

    private void writeOutput(EasyPoster poster, String path) {
        new File("output/text").mkdirs();
        File file = new File(path);
        poster.asFile("png", file.getPath());
        assertTrue(file.exists());
        assertTrue(file.length() > 0);
    }

    private void deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }
}
