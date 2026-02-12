package com.example.CRUD.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrudConfig {
    private boolean enableCreate;
    private boolean enableRead;
    private boolean enableUpdate;
    private boolean enableDelete;
    private ReadOptions readOptions;
}
