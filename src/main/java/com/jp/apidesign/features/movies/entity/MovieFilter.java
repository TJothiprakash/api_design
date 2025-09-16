package com.jp.apidesign.features.movies.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
public class MovieFilter {
    private String name;
    private List<String> contentType;
    private Long minSize;
    private Long maxSize;
    private Instant createdFrom;
    private Instant createdTo;
    private List<String> tags;
    private String tagsMode; // ANY or ALL

    // getters & setters
}
