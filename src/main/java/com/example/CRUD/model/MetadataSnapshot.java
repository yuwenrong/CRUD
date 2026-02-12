package com.example.CRUD.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 元数据快照实体
 * 记录每次生成的元数据历史
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "metadata_snapshot")
public class MetadataSnapshot {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 表名
     */
    @Column(nullable = false)
    private String tableName;
    
    /**
     * 元数据 JSON
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String metadataJson;
    
    /**
     * 生成时间
     */
    @Column(nullable = false)
    private LocalDateTime generatedAt;
    
    /**
     * 生成类型（one-click, sql-only, doc-only）
     */
    @Column(nullable = false)
    private String generationType;
    
    /**
     * 生成结果（success, failed）
     */
    @Column(nullable = false)
    private String status;
    
    /**
     * 备注
     */
    @Column(length = 500)
    private String remark;
    
    /**
     * 输出路径
     */
    @Column(length = 500)
    private String outputPath;
}
