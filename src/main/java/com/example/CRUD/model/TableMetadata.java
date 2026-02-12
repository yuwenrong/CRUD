package com.example.CRUD.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableMetadata {
    private String tableName;
    private String tableComment;
    private String storageEngine;
    private List<FieldMetadata> fields;
    private CrudConfig crudConfig;
    private FrameworkConfig frameworkConfig;
}
