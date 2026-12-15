package com.bytefuture.easy.poster.exception;

/**
 * 模板异常，携带模板字段路径
 *
 * @author biaoy
 * @since 0.3.0
 */
public class TemplateException extends PosterException {

    /**
     * 出错的模板字段路径
     */
    private final String path;

    /**
     * 构造模板异常
     *
     * @param path    模板字段路径
     * @param message 异常信息
     */
    public TemplateException(String path, String message) {
        super(format(path, message));
        this.path = path;
    }

    /**
     * 构造模板异常
     *
     * @param path    模板字段路径
     * @param message 异常信息
     * @param cause   原始异常
     */
    public TemplateException(String path, String message, Throwable cause) {
        super(format(path, message), cause);
        this.path = path;
    }

    /**
     * 获取出错的模板字段路径
     *
     * @return 模板字段路径
     */
    public String getPath() {
        return path;
    }

    private static String format(String path, String message) {
        if (path == null || path.trim().isEmpty()) {
            return message;
        }
        return path + ": " + message;
    }
}
