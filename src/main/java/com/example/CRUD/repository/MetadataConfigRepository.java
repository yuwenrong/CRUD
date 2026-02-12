package com.example.CRUD.repository;

import com.example.CRUD.entity.MetadataConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MetadataConfigRepository extends JpaRepository<MetadataConfigEntity, String> {
    
    /**
     * Find metadata configuration by table name
     */
    Optional<MetadataConfigEntity> findByTableName(String tableName);
    
    /**
     * Check if metadata configuration exists for a table name
     */
    boolean existsByTableName(String tableName);
}
