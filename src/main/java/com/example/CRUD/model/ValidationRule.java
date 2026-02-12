package com.example.CRUD.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationRule {
    private Integer minLength;
    private Integer maxLength;
    private String pattern;
    private Object minValue;
    private Object maxValue;
    private boolean required;
}
