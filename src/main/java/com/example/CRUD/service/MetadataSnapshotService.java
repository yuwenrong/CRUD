package com.example.CRUD.service;

import com.example.CRUD.model.MetadataSnapshot;
import com.example.CRUD.model.TableMetadata;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 元数据快照服务接口
 */
public interface MetadataSnapshotService {
    
    /**
     * 保存快照
     */
    MetadataSnapshot saveSnapshot(TableMetadata metadata, String generationType, String status, String outputPath);
    
    /**
     * 根据表名查询快照历史
     */
    List<MetadataSnapshot> getSnapshotsByTableName(String tableName);
    
    /**
     * 查询最近的快照
     */
    List<MetadataSnapshot> getRecentSnapshots(int limit);
    
    /**
     * 根据 ID 获取快照
     */
    MetadataSnapshot getSnapshotById(Long id);
    
    /**
     * 从快照恢复元数据
     */
    TableMetadata restoreFromSnapshot(Long snapshotId);
    
    /**
     * 删除快照
     */
    void deleteSnapshot(Long id);
    
    /**
     * 查询指定时间范围内的快照
     */
    List<MetadataSnapshot> getSnapshotsByDateRange(LocalDateTime startTime, LocalDateTime endTime);
}
