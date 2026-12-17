package com.bytefuture.easy.poster.font;

import com.bytefuture.easy.poster.exception.PosterException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 字体目录注册表测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class FontRegistryTest {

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
    public void testLoadFontsAndAliasIndex() {
        FontRegistry.LoadedFontSet loaded = FontRegistry.load(FONT_DIR);

        Font sans = loaded.find("EasyPoster Test Sans");
        assertNotNull(sans);
        assertEquals("EasyPoster Test Sans", sans.getFamily());
        assertTrue(sans.canDisplay('字'));
        assertTrue(sans.canDisplay('体'));
        assertTrue(sans.canDisplay('测'));
        assertTrue(sans.canDisplay('试'));
        assertTrue(sans.canDisplay('回'));
        assertTrue(sans.canDisplay('退'));
        assertTrue(sans.canDisplay('图'));
        assertTrue(sans.canDisplay('A'));

        assertNotNull(loaded.find("easypostertestsans"));
        assertNotNull(loaded.find("EASYPOSTERTESTSANS-REGULAR"));
        assertNotNull("case insensitive family lookup", loaded.find("easyposter test sans"));
        assertSame(sans, loaded.find("EasyPosterTestSans-Regular"));
        assertNotNull(loaded.find("EasyPoster Test Block"));
        assertNotNull(loaded.find("easypostertestblock"));
        assertTrue(loaded.getAliases().contains("easypostertestsans"));
    }

    @Test
    public void testLoadCacheAndClear() {
        FontRegistry.LoadedFontSet first = FontRegistry.load(FONT_DIR);
        FontRegistry.LoadedFontSet second = FontRegistry.load(FONT_DIR);
        assertSame(first, second);

        FontRegistry.clear();
        FontRegistry.LoadedFontSet reloaded = FontRegistry.load(FONT_DIR);
        assertTrue(first != reloaded);
        assertNotNull(reloaded.find("EasyPoster Test Sans"));
    }

    @Test
    public void testInvalidDirectoryThrows() {
        String missing = "target/no_such_font_dir_for_test";
        try {
            FontRegistry.load(missing);
            fail("missing directory should throw");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains(missing));
        }

        try {
            FontRegistry.load(new File(FONT_DIR, "README.md").getPath());
            fail("file path should throw");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("README.md"));
        }
    }

    @Test
    public void testCorruptFontSkippedAndNestedCaseInsensitiveScan() throws IOException {
        Path tempDir = Files.createTempDirectory("easy-poster-fonts");
        try {
            Files.copy(Paths.get(FONT_DIR, "EasyPosterTestSans.ttf"), tempDir.resolve("valid.TTF"));
            Files.write(tempDir.resolve("broken.ttf"), "not a font".getBytes(StandardCharsets.UTF_8));
            Path nested = Files.createDirectories(tempDir.resolve("nested"));
            Files.copy(Paths.get(FONT_DIR, "EasyPosterTestBlock.ttf"), nested.resolve("block.otf"));

            FontRegistry.LoadedFontSet loaded = FontRegistry.load(tempDir.toString());
            assertNotNull("valid uppercase extension font should load", loaded.find("EasyPoster Test Sans"));
            assertNotNull("valid nested font should load", loaded.find("valid"));
            assertNull("corrupt font should be skipped", loaded.find("broken"));
            assertNotNull("filename alias should be indexed", loaded.find("block"));
        } finally {
            deleteRecursively(tempDir.toFile());
        }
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
