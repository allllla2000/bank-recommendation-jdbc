package com.example.team_jdbc_project.rulesdb.entity;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.*;

@Converter
public class StringListJsonConverter implements AttributeConverter<List<String>, String> {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    @Override public String convertToDatabaseColumn(List<String> attr) {
        try { return MAPPER.writeValueAsString(attr == null ? List.of() : attr); }
        catch (Exception e) { throw new IllegalStateException(e); }
    }
    @Override public List<String> convertToEntityAttribute(String db) {
        try { return (db == null || db.isBlank()) ? List.of()
                : MAPPER.readValue(db, new TypeReference<>() {}); }
        catch (Exception e) { throw new IllegalStateException(e); }
    }
}