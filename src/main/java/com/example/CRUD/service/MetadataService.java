package com.example.CRUD.service;

import com.example.CRUD.model.TableMetadata;

import java.util.List;

/**
 * Service for managing metadata configurations
 */
public interface MetadataService {
    
    /**
     * Save metadata configuration
     * 
     * @param metadata the table metadata to save
     * @return the saved metadata with generated ID
     */
    TableMetadata saveMetadata(TableMetadata metadata);
    
    /**
     * Get metadata configuration by ID
     * 
     * @param id the metadata ID
     * @return the metadata configuration
     */
    TableMetadata getMetadata(String id);
    
    /**
     * List all metadata configurations
     * 
     * @return list of all metadata configurations
     */
    List<TableMetadata> listMetadata();
    
    /**
     * Delete metadata configuration by ID
     * 
     * @param id the metadata ID to delete
     */
    void deleteMetadata(String id);
    
    /**
     * Export metadata configuration as JSON
     * 
     * @param id the metadata ID to export
     * @return JSON string representation of the metadata
     */
    String exportMetadata(String id);
    
    /**
     * Import metadata configuration from JSON
     * 
     * @param json the JSON string containing metadata
     * @return the imported and saved metadata
     */
    TableMetadata importMetadata(String json);
}
