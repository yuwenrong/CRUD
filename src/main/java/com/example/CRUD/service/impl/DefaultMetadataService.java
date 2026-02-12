package com.example.CRUD.service.impl;

import com.example.CRUD.entity.MetadataConfigEntity;
import com.example.CRUD.model.TableMetadata;
import com.example.CRUD.model.ValidationResult;
import com.example.CRUD.repository.MetadataConfigRepository;
import com.example.CRUD.service.MetadataService;
import com.example.CRUD.service.ValidationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Default implementation of MetadataService
 */
@Service
@RequiredArgsConstructor
public class DefaultMetadataService implements MetadataService {
    
    private final MetadataConfigRepository repository;
    private final ValidationService validationService;
    private final ObjectMapper objectMapper;
    
    @Override
    @Transactional
    public TableMetadata saveMetadata(TableMetadata metadata) {
        // Validate metadata before saving
        ValidationResult validationResult = validationService.validateTableMetadata(metadata);
        if (!validationResult.isValid()) {
            throw new IllegalArgumentException("Invalid metadata: " + 
                String.join(", ", validationResult.getErrors()));
        }
        
        try {
            MetadataConfigEntity entity = new MetadataConfigEntity();
            entity.setMetadata(metadata);
            
            MetadataConfigEntity saved = repository.save(entity);
            return saved.getMetadata();
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize metadata", e);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public TableMetadata getMetadata(String id) {
        MetadataConfigEntity entity = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Metadata not found with id: " + id));
        
        try {
            return entity.getMetadata();
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize metadata", e);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TableMetadata> listMetadata() {
        return repository.findAll().stream()
            .map(entity -> {
                try {
                    return entity.getMetadata();
                } catch (JsonProcessingException e) {
                    throw new RuntimeException("Failed to deserialize metadata", e);
                }
            })
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void deleteMetadata(String id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Metadata not found with id: " + id);
        }
        repository.deleteById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public String exportMetadata(String id) {
        TableMetadata metadata = getMetadata(id);
        
        try {
            return objectMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(metadata);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to export metadata to JSON", e);
        }
    }
    
    @Override
    @Transactional
    public TableMetadata importMetadata(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException("JSON string cannot be null or empty");
        }
        
        TableMetadata metadata;
        try {
            metadata = objectMapper.readValue(json, TableMetadata.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid JSON format: " + e.getMessage(), e);
        }
        
        // Validate the imported metadata
        ValidationResult validationResult = validationService.validateTableMetadata(metadata);
        if (!validationResult.isValid()) {
            throw new IllegalArgumentException("Invalid metadata in JSON: " + 
                String.join(", ", validationResult.getErrors()));
        }
        
        // Save the validated metadata
        return saveMetadata(metadata);
    }
}
