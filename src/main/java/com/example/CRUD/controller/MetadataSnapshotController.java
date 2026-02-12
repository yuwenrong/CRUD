package com.example.CRUD.controller;

import com.example.CRUD.model.MetadataSnapshot;
import com.example.CRUD.model.TableMetadata;
import com.example.CRUD.service.MetadataSnapshotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 元数据快照控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/snapshots")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MetadataSnapshotController {
    
    private final MetadataSnapshotService snapshotService;
    
    /**
     * 获取最近的快照列表
     */
    @GetMapping
    public ResponseEntity<List<MetadataSnapshot>> getRecentSnapshots(
            @RequestParam(defaultValue = "10") int limit) {
        List<MetadataSnapshot> snapshots = snapshotService.getRecentSnapshots(limit);
        return ResponseEntity.ok(snapshots);
    }
    
    /**
     * 根据表名查询快照
     */
    @GetMapping("/table/{tableName}")
    public ResponseEntity<List<MetadataSnapshot>> getSnapshotsByTableName(
            @PathVariable String tableName) {
        List<MetadataSnapshot> snapshots = snapshotService.getSnapshotsByTableName(tableName);
        return ResponseEntity.ok(snapshots);
    }
    
    /**
     * 根据日期范围查询快照
     */
    @GetMapping("/date-range")
    public ResponseEntity<List<MetadataSnapshot>> getSnapshotsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<MetadataSnapshot> snapshots = snapshotService.getSnapshotsByDateRange(startTime, endTime);
        return ResponseEntity.ok(snapshots);
    }
    
    /**
     * 获取快照详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<MetadataSnapshot> getSnapshotById(@PathVariable Long id) {
        MetadataSnapshot snapshot = snapshotService.getSnapshotById(id);
        return ResponseEntity.ok(snapshot);
    }
    
    /**
     * 从快照恢复元数据
     */
    @PostMapping("/{id}/restore")
    public ResponseEntity<TableMetadata> restoreFromSnapshot(@PathVariable Long id) {
        TableMetadata metadata = snapshotService.restoreFromSnapshot(id);
        return ResponseEntity.ok(metadata);
    }
    
    /**
     * 删除快照
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSnapshot(@PathVariable Long id) {
        snapshotService.deleteSnapshot(id);
        return ResponseEntity.noContent().build();
    }
}
