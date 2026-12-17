package com.bytefuture.easy.poster.font;

import com.bytefuture.easy.poster.exception.PosterException;
import lombok.Getter;

import java.awt.Font;
import java.awt.FontFormatException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/**
 * 字体目录扫描与加载注册表
 * 仅在包内缓存已加载字体，不进行进程级字体注册
 *
 * @author biaoy
 * @since 0.4.1
 */
public final class FontRegistry {

    /**
     * 已加载字体集合缓存，键为规范化目录路径
     */
    private static final Map<String, LoadedFontSet> CACHE = new ConcurrentHashMap<>();

    /**
     * 按目录粒度的加载锁
     */
    private static final ConcurrentHashMap<String, Object> LOAD_LOCKS = new ConcurrentHashMap<>();

    private FontRegistry() {
    }

    /**
     * 加载指定目录下的字体
     * 首次访问时递归扫描目录并按相对路径升序加载 ttf/otf 字体文件
     *
     * @param fontDir 字体目录路径，相对路径按 JVM 工作目录解析
     * @return 不可变的已加载字体集合
     */
    public static LoadedFontSet load(String fontDir) {
        if (fontDir == null || fontDir.trim().isEmpty()) {
            throw new PosterException("fontDir can not be blank");
        }
        Path root = Paths.get(fontDir.trim()).toAbsolutePath().normalize();
        String key = root.toString();
        LoadedFontSet cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        Object lock = LOAD_LOCKS.computeIfAbsent(key, k -> new Object());
        synchronized (lock) {
            cached = CACHE.get(key);
            if (cached != null) {
                return cached;
            }
            if (!Files.exists(root) || !Files.isDirectory(root) || !Files.isReadable(root)) {
                throw new PosterException("fontDir is not a readable directory: " + fontDir);
            }
            LoadedFontSet loaded = scan(root, fontDir);
            CACHE.put(key, loaded);
            return loaded;
        }
    }

    /**
     * 清空已加载字体缓存及字体解析缓存
     */
    public static void clear() {
        CACHE.clear();
        LOAD_LOCKS.clear();
        FontResolver.clearCache();
    }

    /**
     * 扫描目录并构建字体索引
     *
     * @param root 规范化后的目录路径
     * @param originalDir 原始配置目录路径，用于错误消息
     * @return 已加载字体集合
     */
    private static LoadedFontSet scan(Path root, String originalDir) {
        List<Path> fontFiles = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(root)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> isFontFile(path.getFileName().toString()))
                    .forEach(fontFiles::add);
        } catch (IOException e) {
            throw new PosterException("failed to scan fontDir: " + originalDir + ", " + e.getMessage());
        }
        fontFiles.sort((left, right) -> {
            String leftRelative = root.relativize(left).toString().replace('\\', '/');
            String rightRelative = root.relativize(right).toString().replace('\\', '/');
            return leftRelative.compareTo(rightRelative);
        });

        Map<String, Font> fontsByAlias = new HashMap<>();
        for (Path fontFile : fontFiles) {
            try {
                File file = fontFile.toFile();
                Font font = Font.createFont(Font.TRUETYPE_FONT, file);
                registerFont(fontsByAlias, font, stripExtension(fontFile.getFileName().toString()));
            } catch (FontFormatException | IOException ignored) {
                // 单个字体文件损坏或格式不支持时跳过，不阻断其余字体加载
            }
        }
        return new LoadedFontSet(root.toString(), fontsByAlias);
    }

    /**
     * 判断文件扩展名是否为支持的字体格式
     */
    private static boolean isFontFile(String fileName) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        return lower.endsWith(".ttf") || lower.endsWith(".otf");
    }

    /**
     * 去除文件名扩展名
     */
    private static String stripExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex > 0 ? fileName.substring(0, dotIndex) : fileName;
    }

    /**
     * 注册字体名称别名，重名时先加载者优先
     */
    private static void registerFont(Map<String, Font> fontsByAlias, Font font, String fileNameAlias) {
        addAlias(fontsByAlias, font.getFamily(), font);
        addAlias(fontsByAlias, font.getFamily(Locale.ENGLISH), font);
        addAlias(fontsByAlias, font.getFontName(), font);
        addAlias(fontsByAlias, font.getFontName(Locale.ENGLISH), font);
        addAlias(fontsByAlias, font.getPSName(), font);
        addAlias(fontsByAlias, fileNameAlias, font);
    }

    /**
     * 以小写名称注册别名
     */
    private static void addAlias(Map<String, Font> fontsByAlias, String alias, Font font) {
        if (alias == null) {
            return;
        }
        String normalized = alias.trim().toLowerCase(Locale.ROOT);
        if (!normalized.isEmpty() && !fontsByAlias.containsKey(normalized)) {
            fontsByAlias.put(normalized, font);
        }
    }

    /**
     * 不可变的已加载字体集合
     */
    @Getter
    public static final class LoadedFontSet {

        /**
         * 字体目录规范化路径
         */
        private final String directory;

        /**
         * 小写别名到基础字体的不可变映射
         */
        private final Map<String, Font> fontsByAlias;

        private LoadedFontSet(String directory, Map<String, Font> fontsByAlias) {
            this.directory = directory;
            this.fontsByAlias = Collections.unmodifiableMap(new HashMap<>(fontsByAlias));
        }

        /**
         * 按名称查找已加载字体
         *
         * @param name 字体名称、别名或去扩展名文件名
         * @return 基础字体，未找到时返回 null
         */
        public Font find(String name) {
            if (name == null) {
                return null;
            }
            String normalized = name.trim().toLowerCase(Locale.ROOT);
            if (normalized.isEmpty()) {
                return null;
            }
            return fontsByAlias.get(normalized);
        }

        /**
         * 获取全部已注册别名
         *
         * @return 不可变别名集合
         */
        public java.util.Set<String> getAliases() {
            return fontsByAlias.keySet();
        }
    }
}
