package com.bytefuture.easy.poster.font;

import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.basic.text.style.ResolvedStyleContext;
import com.bytefuture.easy.poster.element.basic.text.style.TextStyleResolver;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.model.Config;
import com.bytefuture.easy.poster.model.PosterContext;
import com.bytefuture.easy.poster.model.TextSpan;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 字体解析与回退链测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class FontResolverTest {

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
    public void testResolveLoadedFontWithStyleAndSize() {
        Config config = new Config();
        config.setFontDir(FONT_DIR);

        Font first = FontResolver.resolve("EasyPoster Test Sans", Font.BOLD, 30, config);
        Font second = FontResolver.resolve("easypostertestsans", Font.BOLD, 30, config);
        assertEquals("EasyPoster Test Sans", first.getFamily());
        assertEquals(30, first.getSize());
        assertEquals(Font.BOLD, first.getStyle());
        assertSame("derived font should be cached", first, second);
    }

    @Test
    public void testLoadedFontPriorityOverSystemFont() throws IOException {
        Path tempDir = Files.createTempDirectory("easy-poster-dialog-font");
        try {
            Files.copy(Paths.get(FONT_DIR, "EasyPosterTestSans.ttf"), tempDir.resolve("Dialog.ttf"));
            Config config = new Config();
            config.setFontDir(tempDir.toString());
            Font resolved = FontResolver.resolve("Dialog", Font.PLAIN, 24, config);
            assertEquals("fontDir registry should take priority over system logical font",
                    "EasyPoster Test Sans", resolved.getFamily());
        } finally {
            deleteRecursively(tempDir.toFile());
        }
    }

    @Test
    public void testFallbackChainAndDefensiveCopy() {
        Config config = new Config();
        config.setFontDir(FONT_DIR);
        List<String> input = new ArrayList<>(Arrays.asList(null, " ", "MissingFont", "EasyPoster Test Block"));
        config.setFontFallback(input);
        input.add("EasyPoster Test Sans");

        assertEquals(2, config.getFontFallback().size());
        Font resolved = FontResolver.resolve("NotExistFont", Font.PLAIN, 24, config);
        assertEquals("EasyPoster Test Block", resolved.getFamily());
        assertEquals(24, resolved.getSize());
    }

    @Test
    public void testLogicalFontFallbackWithoutFontDir() {
        Config config = new Config();
        Font resolved = FontResolver.resolve("totally-missing-font-name", Font.PLAIN, 20, config);
        assertNotNull(resolved);
        assertEquals(20, resolved.getSize());
        assertTrue("expected logical fallback but got " + resolved.getFamily(),
                "SansSerif".equalsIgnoreCase(resolved.getFamily())
                        || "Dialog".equalsIgnoreCase(resolved.getFamily()));
    }

    @Test
    public void testExplicitFontSkipsResolution() {
        Config config = new Config();
        config.setFontDir(FONT_DIR);
        config.setFontName("EasyPoster Test Sans");
        Font explicit = new Font(Font.DIALOG, Font.ITALIC, 22);
        config.setFont(explicit);
        assertSame(explicit, FontResolver.resolveBaseFont(config));
    }

    @Test
    public void testInvalidFontDirThrowsOnResolve() {
        String missing = "target/no_such_font_dir_for_font_resolver";
        Config config = new Config();
        config.setFontDir(missing);
        try {
            FontResolver.resolve("AnyFont", Font.PLAIN, 18, config);
            fail("invalid fontDir should throw");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains(missing));
        }
    }

    @Test
    public void testSpanFontOverrideAndBaseConfigFont() {
        Config config = new Config();
        config.setFontDir(FONT_DIR);
        config.setFontName("EasyPoster Test Sans");
        config.setFontSize(26);
        PosterContext context = createContext(config);

        TextElement blockDefault = TextElement.of("默认字体");
        ResolvedStyleContext baseContext = new TextStyleResolver().resolve(blockDefault, context);
        assertEquals("EasyPoster Test Sans", baseContext.getBaseFont().getFamily());
        assertEquals(26, baseContext.getBaseFont().getSize());

        TextElement spanOverride = TextElement.of(
                TextSpan.of("回退").setFontName("EasyPoster Test Block").setFontSize(30),
                TextSpan.of("默认"));
        ResolvedStyleContext overrideContext = new TextStyleResolver().resolve(spanOverride, context);
        assertEquals("EasyPoster Test Block", overrideContext.getResolvedTextSpans().get(0).getStyle().getFont().getFamily());
        assertEquals(30, overrideContext.getResolvedTextSpans().get(0).getStyle().getFont().getSize());
        assertEquals("EasyPoster Test Sans", overrideContext.getResolvedTextSpans().get(1).getStyle().getFont().getFamily());
        assertEquals(26, overrideContext.getResolvedTextSpans().get(1).getStyle().getFont().getSize());

        Font explicitFont = new Font(Font.DIALOG, Font.PLAIN, 28);
        TextElement explicitBlock = TextElement.of("显式字体");
        explicitBlock.setFont(explicitFont).setFontSize(28);
        ResolvedStyleContext explicitContext = new TextStyleResolver().resolve(explicitBlock, context);
        assertSame(explicitFont, explicitContext.getBaseFont());
        assertEquals("Dialog", explicitContext.getResolvedTextSpans().get(0).getStyle().getFont().getFamily());
    }

    @Test
    public void testConcurrentResolveIsSafe() throws Exception {
        final Config config = new Config();
        config.setFontDir(FONT_DIR);
        int threads = 8;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            List<Callable<Font>> tasks = new ArrayList<>();
            for (int i = 0; i < 64; i++) {
                final int index = i;
                tasks.add(() -> FontResolver.resolve(
                        index % 2 == 0 ? "EasyPoster Test Sans" : "missing-" + index,
                        index % 3 == 0 ? Font.BOLD : Font.PLAIN,
                        18 + (index % 10), config));
            }
            List<Future<Font>> futures = executor.invokeAll(tasks);
            for (int i = 0; i < futures.size(); i++) {
                Font font = futures.get(i).get();
                assertNotNull(font);
                if (i % 2 == 0) {
                    assertEquals("EasyPoster Test Sans", font.getFamily());
                } else {
                    assertTrue("SansSerif".equalsIgnoreCase(font.getFamily())
                            || "Dialog".equalsIgnoreCase(font.getFamily()));
                }
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private PosterContext createContext(Config config) {
        BufferedImage image = new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        PosterContext context = new PosterContext();
        context.setConfig(config);
        context.setGraphics(graphics);
        graphics.dispose();
        return context;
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
