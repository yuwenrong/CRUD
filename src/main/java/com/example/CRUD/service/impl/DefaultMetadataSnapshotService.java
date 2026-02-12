package com.example.CRUD.service.impl;

import com.example.CRUD.model.MetadataSnapshot;
import com.example.CRUD.model.TableMetadata;
import com.example.CRUD.repository.MetadataSnapshotRepository;
import com.example.CRUD.service.MetadataSnapshotService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 元数据快照服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DefaultMetadataSnapshotService implements MetadataSnapshotService {
    
    private final MetadataSnapshotRepository snapshotRepository;
    private final ObjectMapper objectMapper;
    
    @Override
    @Transactional
    public MetadataSnapshot saveSnapshot(TableMetadata metadata, String generationType, 
                                        String status, String outputPath) {
        try {
            // 将元数据转换为 JSON
            String metadataJson = objectMapper.writeValueAsString(metadata);
            
            // 创建快照
            MetadataSnapshot snapshot = MetadataSnapshot.builder()
                    .tableName(metadata.getTableName())
                    .metadataJson(metadataJson)
                    .generatedAt(LocalDateTime.now())
                    .generationType(generationType)
                    .status(status)
                    .outputPath(outputPath)
                    .remark(metadata.getTableComment())
                    .build();
            
            MetadataSnapshot saved = snapshotRepository.save(snapshot);
            log.info("Saved metadata snapshot: id={}, table={}, type={}", 
                    saved.getId(), saved.getTableName(), generationType);
            
            return saved;
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize metadata to JSON", e);
            throw new RuntimeException("Failed to save metadata snapshot", e);
        }
    }
    
    @Override
    public List<MetadataSnapshot> getSnapshotsByTableName(String tableName) {
        return snapshotRepository.findByTableNameOrderByGeneratedAtDesc(tableName);
    }
    
    @Override
    public List<MetadataSnapshot> getRecentSnapshots(int limit) {
        if (limit <= 0 || limit > 100) {
            limit = 10;
        }
        return snapshotRepository.findTop10ByOrderByGeneratedAtDesc();
    }
    
    @Override
    public MetadataSnapshot getSnapshotById(Long id) {
        return snapshotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Snapshot not found: " + id));
    }
    
    @Override
    public TableMetadata restoreFromSnapshot(Long snapshotId) {
        MetadataSnapshot snapshot = getSnapshotById(snapshotId);
        
        try {
            TableMetadata metadata = objectMapper.readValue(
                    snapshot.getMetadataJson(), TableMetadata.class);
            
            log.info("Restored metadata from snapshot: id={}, table={}", 
                    snapshotId, metadata.getTableName());
            
            return metadata;
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize metadata from JSON", e);
            throw new RuntimeException("Failed to restore metadata from snapshot", e);
        }
    }
    
    @Override
    @Transactional
    public void deleteSnapshot(Long id) {
        snapshotRepository.deleteById(id);
        log.info("Deleted metadata snapshot: id={}", id);
    }
    
    @Override
    public List<MetadataSnapshot> getSnapshotsByDateRange(LocalDateTime startTime, LocalDateTime endTime) {
        return snapshotRepository.findByGeneratedAtBetweenOrderByGeneratedAtDesc(startTime, endTime);
    }
}
