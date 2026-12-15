package com.bytefuture.easy.poster.options;

import com.bytefuture.easy.poster.exception.PosterException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

/**
 * PosterOptions 测试
 *
 * @author biaoy
 * @since 2026/12/13
 */
public class PosterOptionsTest {

    /**
     * 默认配置
     */
    @Test
    public void testDefaults() {
        PosterOptions options = PosterOptions.builder().size(100, 200).build();

        assertEquals(100, options.getWidth());
        assertEquals(200, options.getHeight());
        assertEquals(96, options.getDpi());
        assertNotNull(options.getBackground());
    }

    /**
     * 自定义背景
     */
    @Test
    public void testCustomBackground() {
        Background background = Backgrounds.transparent();
        PosterOptions options = PosterOptions.builder()
                .size(100, 200)
                .dpi(300)
                .background(background)
                .build();

        assertEquals(300, options.getDpi());
        assertSame(background, options.getBackground());
    }

    /**
     * 缺少宽度
     */
    @Test(expected = PosterException.class)
    public void testMissingWidth() {
        PosterOptions.builder().height(100).build();
    }

    /**
     * 高度非法
     */
    @Test(expected = PosterException.class)
    public void testInvalidHeight() {
        PosterOptions.builder().size(100, 0).build();
    }

    /**
     * 分辨率非法
     */
    @Test(expected = PosterException.class)
    public void testInvalidDpi() {
        PosterOptions.builder().size(100, 100).dpi(0).build();
    }

    /**
     * 背景为空
     */
    @Test(expected = PosterException.class)
    public void testNullBackground() {
        PosterOptions.builder().size(100, 100).background(null).build();
    }
}
