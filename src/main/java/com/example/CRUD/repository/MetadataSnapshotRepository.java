package com.example.CRUD.repository;

import com.example.CRUD.model.MetadataSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 元数据快照仓库
 */
@Repository
public interface MetadataSnapshotRepository extends JpaRepository<MetadataSnapshot, Long> {
    
    /**
     * 根据表名查询快照列表
     */
    List<MetadataSnapshot> findByTableNameOrderByGeneratedAtDesc(String tableName);
    
    /**
     * 查询指定时间范围内的快照
     */
    List<MetadataSnapshot> findByGeneratedAtBetweenOrderByGeneratedAtDesc(
            LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查询最近的 N 条快照
     */
    List<MetadataSnapshot> findTop10ByOrderByGeneratedAtDesc();
}
