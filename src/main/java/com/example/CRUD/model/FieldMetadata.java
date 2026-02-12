package com.example.CRUD.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldMetadata {
    private String fieldName;
    private String dbType;
    private String javaType;
    
    @JsonProperty("isPrimaryKey")
    private boolean isPrimaryKey;
    
    @JsonProperty("isNullable")
    private boolean isNullable;
    
    private String defaultValue;
    private Integer length;
    private Integer precision;
    private Integer scale;
    private String comment;
    private ValidationRule validation;
}
