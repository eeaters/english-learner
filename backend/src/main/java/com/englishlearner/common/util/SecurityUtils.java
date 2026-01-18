package com.englishlearner.common.util;

/**
 * 安全相关的工具类
 */
public final class SecurityUtils {

    private SecurityUtils() {
        // 工具类，禁止实例化
    }

    /**
     * 掩码 IP 地址，仅用于日志记录（保护隐私）
     * 保留前两段，后面用 *** 代替
     *
     * @param ip IP 地址
     * @return 掩码后的 IP 地址
     */
    public static String maskIpAddress(String ip) {
        if (ip == null || ip.isEmpty()) {
            return "unknown";
        }
        // 简单掩码：保留前两段，后面用***代替
        String[] parts = ip.split("\\.");
        if (parts.length >= 2) {
            return parts[0] + "." + parts[1] + ".***.***";
        }
        return "***.***.***.***";
    }

    /**
     * 验证文件扩展名是否允许
     *
     * @param filename 文件名
     * @param allowedExtensions 允许的扩展名列表（不含点，如 "pdf", "docx"）
     * @return 是否允许
     */
    public static boolean isAllowedFileType(String filename, String... allowedExtensions) {
        if (filename == null || filename.isEmpty()) {
            return false;
        }
        String lower = filename.toLowerCase();
        for (String ext : allowedExtensions) {
            if (lower.endsWith("." + ext)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 格式化文件大小显示
     *
     * @param bytes 字节数
     * @return 格式化后的字符串（如 "1.5 MB"）
     */
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        char unit = "KMGTPE".charAt(exp - 1);
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), unit);
    }
}
