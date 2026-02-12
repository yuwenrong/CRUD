package com.example.CRUD.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FrameworkConfig {
    private String templateEngine;
    private String basePackage;
    private String outputDirectory;
    private String backendFramework;
    private String frontendFramework;
}
