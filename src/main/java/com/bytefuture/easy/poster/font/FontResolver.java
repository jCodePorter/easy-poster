package com.bytefuture.easy.poster.font;

import com.bytefuture.easy.poster.model.Config;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 字体解析器
 * 按 fontDir 注册表、系统字体、回退链与逻辑字体顺序解析可用字体
 *
 * @author biaoy
 * @since 0.4.1
 */
public final class FontResolver {

    /**
     * 最终兜底的 JDK 逻辑字体链
     */
    private static final String[] LOGICAL_FALLBACKS = {"SansSerif", "Dialog"};

    /**
     * 派生字体缓存，键为字体标识与样式字号
     */
    private static final Map<String, Font> DERIVED_FONT_CACHE = new ConcurrentHashMap<>();

    /**
     * 系统已安装字体的别名索引
     */
    private static volatile Map<String, Font> systemFontIndex;

    private FontResolver() {
    }

    /**
     * 解析基础字体
     * 配置中显式指定的 Font 优先级最高，不再重新解析
     *
     * @param config 全局配置
     * @return 解析得到的字体
     */
    public static Font resolveBaseFont(Config config) {
        if (config == null) {
            return new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        }
        if (config.getFont() != null) {
            return config.getFont();
        }
        return resolve(config.getFontName(), config.getFontStyle(), config.getFontSize(), config);
    }

    /**
     * 按名称与回退链解析字体
     *
     * @param fontName 请求字体名称
     * @param style    字体样式
     * @param size     字体字号
     * @param config   全局配置
     * @return 解析得到的字体
     */
    public static Font resolve(String fontName, int style, int size, Config config) {
        FontRegistry.LoadedFontSet loadedFonts = null;
        if (config != null && config.getFontDir() != null && !config.getFontDir().trim().isEmpty()) {
            loadedFonts = FontRegistry.load(config.getFontDir());
        }

        List<String> candidates = new ArrayList<>();
        addCandidate(candidates, fontName);
        if (config != null && config.getFontFallback() != null) {
            for (String fallback : config.getFontFallback()) {
                addCandidate(candidates, fallback);
            }
        }
        for (String candidate : candidates) {
            Font baseFont = findRegisteredFont(loadedFonts, candidate);
            if (baseFont != null) {
                return deriveCached(baseFont, style, size);
            }
            Font systemFont = findSystemFont(candidate);
            if (systemFont != null) {
                return deriveCached(systemFont, style, size);
            }
        }

        Map<String, Font> systemFonts = getSystemFontIndex();
        for (String logical : LOGICAL_FALLBACKS) {
            Font systemFont = systemFonts.get(normalize(logical));
            if (systemFont != null) {
                return deriveCached(systemFont, style, size);
            }
            Font logicalFont = new Font(logical, style, size);
            if (logicalFont.getFamily() != null && !logicalFont.getFamily().isEmpty()) {
                String key = "logical|" + logical + "|" + style + "|" + size;
                Font cached = DERIVED_FONT_CACHE.get(key);
                if (cached != null) {
                    return cached;
                }
                DERIVED_FONT_CACHE.putIfAbsent(key, logicalFont);
                return logicalFont;
            }
        }
        return new Font(Font.SANS_SERIF, style, size);
    }

    /**
     * 清空字体派生与系统字体索引缓存
     */
    static void clearCache() {
        DERIVED_FONT_CACHE.clear();
        systemFontIndex = null;
    }

    /**
     * 添加非空候选字体名称
     */
    private static void addCandidate(List<String> candidates, String candidate) {
        if (candidate == null) {
            return;
        }
        String trimmed = candidate.trim();
        if (!trimmed.isEmpty()) {
            candidates.add(trimmed);
        }
    }

    /**
     * 在字体目录注册表中查找字体
     */
    private static Font findRegisteredFont(FontRegistry.LoadedFontSet loadedFonts, String name) {
        if (loadedFonts == null) {
            return null;
        }
        return loadedFonts.find(name);
    }

    /**
     * 在系统已安装字体中查找字体
     */
    private static Font findSystemFont(String name) {
        if (name == null) {
            return null;
        }
        return getSystemFontIndex().get(normalize(name));
    }

    /**
     * 获取系统字体索引，首次调用时构建
     */
    private static Map<String, Font> getSystemFontIndex() {
        Map<String, Font> index = systemFontIndex;
        if (index != null) {
            return index;
        }
        synchronized (FontResolver.class) {
            index = systemFontIndex;
            if (index != null) {
                return index;
            }
            Map<String, Font> built = new HashMap<>();
            try {
                GraphicsEnvironment environment = GraphicsEnvironment.getLocalGraphicsEnvironment();
                for (Font font : environment.getAllFonts()) {
                    addSystemAlias(built, font.getFamily(), font);
                    addSystemAlias(built, font.getFamily(Locale.ENGLISH), font);
                    addSystemAlias(built, font.getFontName(), font);
                    addSystemAlias(built, font.getFontName(Locale.ENGLISH), font);
                    addSystemAlias(built, font.getPSName(), font);
                }
                for (String family : environment.getAvailableFontFamilyNames()) {
                    String normalized = normalize(family);
                    if (!normalized.isEmpty() && !built.containsKey(normalized)) {
                        built.put(normalized, new Font(family, Font.PLAIN, 1));
                    }
                }
            } catch (Throwable ignored) {
                // 无图形环境时退化为逻辑字体兜底
            }
            index = Collections.unmodifiableMap(built);
            systemFontIndex = index;
            return index;
        }
    }

    /**
     * 注册系统字体别名，已存在时保留先注册项
     */
    private static void addSystemAlias(Map<String, Font> index, String alias, Font font) {
        String normalized = normalize(alias);
        if (!normalized.isEmpty() && !index.containsKey(normalized)) {
            index.put(normalized, font);
        }
    }

    /**
     * 规范化字体名称
     */
    private static String normalize(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * 按样式与字号派生并缓存字体
     */
    private static Font deriveCached(Font baseFont, int style, int size) {
        String key = baseFont.getFamily(Locale.ENGLISH) + "|" + baseFont.getFontName(Locale.ENGLISH)
                + "|" + baseFont.getPSName() + "|" + style + "|" + size;
        Font cached = DERIVED_FONT_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        Font derived = baseFont.deriveFont(style, (float) size);
        Font existing = DERIVED_FONT_CACHE.putIfAbsent(key, derived);
        return existing != null ? existing : derived;
    }
}
