package com.example.CRUD.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 验证结果类
 * 包含验证是否通过、错误信息和警告信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResult {
    
    /**
     * 验证是否通过
     */
    @JsonProperty("isValid")
    private boolean isValid;
    
    /**
     * 错误信息列表
     */
    @Builder.Default
    private List<String> errors = new ArrayList<>();
    
    /**
     * 警告信息列表
     */
    @Builder.Default
    private List<String> warnings = new ArrayList<>();
    
    /**
     * 创建一个成功的验证结果
     */
    public static ValidationResult success() {
        return ValidationResult.builder()
                .isValid(true)
                .build();
    }
    
    /**
     * 创建一个失败的验证结果
     */
    public static ValidationResult failure(String error) {
        return ValidationResult.builder()
                .isValid(false)
                .errors(new ArrayList<>(List.of(error)))
                .build();
    }
    
    /**
     * 创建一个失败的验证结果（多个错误）
     */
    public static ValidationResult failure(List<String> errors) {
        return ValidationResult.builder()
                .isValid(false)
                .errors(new ArrayList<>(errors))
                .build();
    }
    
    /**
     * 添加错误信息
     */
    public void addError(String error) {
        this.errors.add(error);
        this.isValid = false;
    }
    
    /**
     * 添加警告信息
     */
    public void addWarning(String warning) {
        this.warnings.add(warning);
    }
}
