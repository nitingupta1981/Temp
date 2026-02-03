package com.algorithmcomparison.service;

import com.algorithmcomparison.model.Dataset;
import com.algorithmcomparison.model.DatasetCharacteristics;
import com.algorithmcomparison.model.AlgorithmRecommendation;
import com.algorithmcomparison.util.DatasetGenerator;
import com.algorithmcomparison.util.DatasetAnalyzer;
import com.algorithmcomparison.util.AlgorithmRecommendationEngine;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service for managing datasets.
 * 
 * Provides functionality for:
 * - Generating datasets with various characteristics
 * - Storing and retrieving datasets
 * - Analyzing dataset properties
 * - Getting algorithm recommendations
 * 
 * @author Algorithm Comparison Team
 * @version 1.0 (Simplified - single-user)
 */
@Service
public class DatasetService {

    // Simple in-memory storage: datasetId -> Dataset
    private final Map<String, Dataset> datasetStore = new HashMap<>();
    
    // Benchmark dataset counter
    private int benchmarkCounter = 0;

    /**
     * Gets and increments the benchmark counter.
     * 
     * @return Next benchmark sequence number
     */
    private int getNextBenchmarkSequence() {
        return ++benchmarkCounter;
    }

    /**
     * Generates a new dataset based on type and size.
     * 
     * @param type Dataset type: RANDOM, SORTED, or REVERSE_SORTED
     * @param size Number of elements
     * @param minValue Minimum value range (for integers)
     * @param maxValue Maximum value range (for integers)
     * @param dataType Data type: INTEGER or STRING
     * @return Generated dataset
     */
    public Dataset generateDataset(String type, int size, int minValue, int maxValue, String dataType) {
        Dataset dataset;
        
        if ("STRING".equalsIgnoreCase(dataType)) {
            String[] data;
            switch (type.toUpperCase()) {
                case "SORTED":
                    data = DatasetGenerator.generateSortedStrings(size);
                    break;
                case "REVERSE_SORTED":
                    data = DatasetGenerator.generateReverseSortedStrings(size);
                    break;
                case "RANDOM":
                default:
                    data = DatasetGenerator.generateRandomStrings(size);
                    break;
            }
            dataset = new Dataset(data, type.toUpperCase());
        } else {
            // Default to INTEGER
            int[] data;
            switch (type.toUpperCase()) {
                case "SORTED":
                    data = DatasetGenerator.generateSorted(size, minValue, maxValue);
                    break;
                case "REVERSE_SORTED":
                    data = DatasetGenerator.generateReverseSorted(size, minValue, maxValue);
                    break;
                case "RANDOM":
                default:
                    data = DatasetGenerator.generateRandom(size, minValue, maxValue);
                    break;
            }
            dataset = new Dataset(data, type.toUpperCase());
        }

        datasetStore.put(dataset.getId(), dataset);
        return dataset;
    }

    /**
     * Generates a new dataset based on type and size.
     * 
     * @param type Dataset type: RANDOM, SORTED, or REVERSE_SORTED
     * @param size Number of elements
     * @param minValue Minimum value range
     * @param maxValue Maximum value range
     * @return Generated dataset
     */
    public Dataset generateDataset(String type, int size, int minValue, int maxValue) {
        return generateDataset(type, size, minValue, maxValue, "INTEGER");
    }

    /**
     * Generates a dataset with default value range [1, 10000].
     * 
     * @param type Dataset type
     * @param size Number of elements
     * @return Generated dataset
     */
    public Dataset generateDataset(String type, int size) {
        return generateDataset(type, size, 1, 10000);
    }

    /**
     * Generates a dataset specifically for benchmarking with a descriptive name.
     * This helps users identify auto-generated benchmark datasets.
     * 
     * @param type Dataset type
     * @param size Number of elements
     * @param dataType Data type (INTEGER or STRING)
     * @return Generated dataset with benchmark naming
     */
    public Dataset generateBenchmarkDataset(String type, int size, String dataType) {
        Dataset dataset = generateDataset(type, size, 1, 10000, dataType);
        
        // Get sequence number
        int sequence = getNextBenchmarkSequence();
        
        // Update the name to indicate it's a benchmark dataset with data type and sequence
        String dataTypeLabel = "STRING".equals(dataset.getDataType()) ? "STR" : "INT";
        String benchmarkName = String.format("Benchmark #%d %s_%s - Size %d", sequence, type, dataTypeLabel, size);
        dataset.setName(benchmarkName);
        
        // Re-store the dataset with updated name
        datasetStore.put(dataset.getId(), dataset);
        
        return dataset;
    }

    /**
     * Generates an INTEGER benchmark dataset.
     * 
     * @param type Dataset type
     * @param size Number of elements
     * @return Generated INTEGER dataset with benchmark naming
     */
    public Dataset generateBenchmarkDataset(String type, int size) {
        return generateBenchmarkDataset(type, size, "INTEGER");
    }

    /**
     * Stores a custom dataset from user-provided data.
     * 
     * @param data Array of integers
     * @param name Optional name for the dataset
     * @return Stored dataset
     */
    public Dataset storeCustomDataset(int[] data, String name) {
        String datasetName = (name != null && !name.isEmpty()) ? name : "CUSTOM";
        Dataset dataset = new Dataset(datasetName, data, "CUSTOM");
        
        datasetStore.put(dataset.getId(), dataset);
        return dataset;
    }

    /**
     * Stores a custom dataset from user-provided string data.
     * 
     * @param data Array of strings
     * @param name Optional name for the dataset
     * @return Stored dataset
     */
    public Dataset storeCustomDataset(String[] data, String name) {
        String datasetName = (name != null && !name.isEmpty()) ? name : "CUSTOM";
        Dataset dataset = new Dataset(datasetName, data, "CUSTOM");
        
        datasetStore.put(dataset.getId(), dataset);
        return dataset;
    }

    /**
     * Retrieves a dataset by ID.
     * 
     * @param datasetId The dataset ID
     * @return Dataset if found, null otherwise
     */
    public Dataset getDataset(String datasetId) {
        return datasetStore.get(datasetId);
    }

    /**
     * Gets all stored datasets.
     * 
     * @return List of all datasets
     */
    public List<Dataset> getAllDatasets() {
        return new ArrayList<>(datasetStore.values());
    }

    /**
     * Deletes a dataset by ID.
     * 
     * @param datasetId The dataset ID
     * @return true if deleted, false if not found
     */
    public boolean deleteDataset(String datasetId) {
        return datasetStore.remove(datasetId) != null;
    }

    /**
     * Analyzes dataset characteristics.
     * 
     * @param datasetId The dataset ID
     * @return DatasetCharacteristics with analysis results
     * @throws IllegalArgumentException if dataset not found
     */
    public DatasetCharacteristics analyzeDataset(String datasetId) {
        Dataset dataset = getDataset(datasetId);
        if (dataset == null) {
            throw new IllegalArgumentException("Dataset not found: " + datasetId);
        }

        // Handle both INTEGER and STRING datasets
        if ("STRING".equals(dataset.getDataType())) {
            // Verify string data is not null
            if (dataset.getStringData() == null) {
                throw new IllegalStateException(
                    "Dataset '" + dataset.getName() + "' has no string data to analyze."
                );
            }
            return DatasetAnalyzer.analyze(dataset.getStringData());
        } else {
            // Verify integer data is not null
            if (dataset.getData() == null) {
                throw new IllegalStateException(
                    "Dataset '" + dataset.getName() + "' has no data to analyze."
                );
            }
            return DatasetAnalyzer.analyze(dataset.getData());
        }
    }

    /**
     * Gets algorithm recommendation for a dataset.
     * 
     * @param datasetId The dataset ID
     * @param operationType "SORT" or "SEARCH"
     * @return Algorithm recommendation
     */
    public AlgorithmRecommendation getRecommendation(String datasetId, String operationType) {
        DatasetCharacteristics characteristics = analyzeDataset(datasetId);
        
        if ("SEARCH".equalsIgnoreCase(operationType)) {
            return AlgorithmRecommendationEngine.recommendSearchingAlgorithm(characteristics);
        } else {
            return AlgorithmRecommendationEngine.recommendSortingAlgorithm(characteristics);
        }
    }

    /**
     * Clears all stored datasets.
     */
    public void clearAllDatasets() {
        datasetStore.clear();
        benchmarkCounter = 0;
    }

    /**
     * Gets the total number of stored datasets.
     * 
     * @return Dataset count
     */
    public int getDatasetCount() {
        return datasetStore.size();
    }
}
