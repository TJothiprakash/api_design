package com.jp.apidesign.features.files.utils;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;

import java.util.List;
import java.util.Map;

public class CsvUtils {

    private static final CsvMapper mapper = new CsvMapper();

    public static String toCsv(List<Map<String, Object>> data) throws Exception {
        if (data.isEmpty()) return "";

        // Build schema from keys of first row
        CsvSchema.Builder schemaBuilder = CsvSchema.builder();
        data.get(0).keySet().forEach(schemaBuilder::addColumn);
        CsvSchema schema = schemaBuilder.build().withHeader();

        // Convert list of maps to CSV
        return mapper.writer(schema).writeValueAsString(data);
    }
}
