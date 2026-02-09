package com.distribuida.books.service;

import org.modelmapper.ModelMapper;

/**
 * Singleton service for ModelMapper instance
 */
public class MapperService {
    
    private static final ModelMapper MAPPER = new ModelMapper();
    
    private MapperService() {
        // Private constructor to prevent instantiation
    }
    
    public static ModelMapper getMapper() {
        return MAPPER;
    }
}
