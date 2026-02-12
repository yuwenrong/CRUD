package com.example.CRUD.entity;

import com.example.CRUD.model.TableMetadata;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "metadata_config")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetadataConfigEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private String id;
    
    @Column(nullable = false)
    private String tableName;
    
    @Column(columnDefinition = "TEXT")
    private String metadataJson;
    
    @Column
    private LocalDateTime createdAt;
    
    @Column
    private LocalDateTime updatedAt;
    
    @Transient
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * Convert TableMetadata to JSON string
     */
    public void setMetadata(TableMetadata metadata) throws JsonProcessingException {
        this.metadataJson = objectMapper.writeValueAsString(metadata);
        this.tableName = metadata.getTableName();
    }
    
    /**
     * Convert JSON string to TableMetadata
     */
    public TableMetadata getMetadata() throws JsonProcessingException {
        if (metadataJson == null) {
            return null;
        }
        return objectMapper.readValue(metadataJson, TableMetadata.class);
    }
}
