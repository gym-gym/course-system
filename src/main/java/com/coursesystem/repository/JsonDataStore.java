package com.coursesystem.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

class JsonDataStore {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .enable(SerializationFeature.INDENT_OUTPUT)
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private static final String DATA_DIR = "data";

    static {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdir();
        }
    }

    static <T> List<T> readList(String fileName, TypeReference<List<T>> typeRef) {
        File file = new File(DATA_DIR, fileName);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try {
            return MAPPER.readValue(file, typeRef);
        } catch (IOException e) {
            System.err.println("读取数据文件失败: " + fileName + " - " + e.getMessage());
            return new ArrayList<>();
        }
    }

    static <T> void writeList(String fileName, List<T> data) {
        File file = new File(DATA_DIR, fileName);
        try {
            MAPPER.writeValue(file, data);
        } catch (IOException e) {
            System.err.println("写入数据文件失败: " + fileName + " - " + e.getMessage());
        }
    }
}
