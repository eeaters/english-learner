package com.englishlearner.notebook;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

/**
 * 笔记本相关配置
 */
@Component
@Validated
@ConfigurationProperties(prefix = "notebook")
public class NotebookProperties {

    /**
     * 用户最大笔记本数量
     */
    @Min(1)
    private int maxNotebooks = 5;

    /**
     * 文件上传最大大小（字节）
     */
    @Min(1024) // 至少 1KB
    private long maxFileSize = 10L * 1024 * 1024; // 10MB

    /**
     * 允许的文件扩展名
     */
    @NotEmpty
    private String[] allowedExtensions = {"pdf", "doc", "docx"};

    public int getMaxNotebooks() {
        return maxNotebooks;
    }

    public void setMaxNotebooks(int maxNotebooks) {
        this.maxNotebooks = maxNotebooks;
    }

    public long getMaxFileSize() {
        return maxFileSize;
    }

    public void setMaxFileSize(long maxFileSize) {
        this.maxFileSize = maxFileSize;
    }

    public String[] getAllowedExtensions() {
        return allowedExtensions;
    }

    public void setAllowedExtensions(String[] allowedExtensions) {
        this.allowedExtensions = allowedExtensions;
    }
}
