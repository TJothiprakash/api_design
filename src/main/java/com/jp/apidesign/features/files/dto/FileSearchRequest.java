package com.jp.apidesign.features.files.dto;


import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class FileSearchRequest {
    private Filters filters;
    private Pagination pagination;
    private List<String> sort;
    private List<String> fields;

    @Getter
    @Setter
    public static class Filters {
        private String nameContains;
        private Long minSize;
        private Long maxSize;
        private Set<String> tags;
        private Set<String> ownerIds;
        private Instant createdFrom;
        private Instant createdTo;
    }

    @Getter
    @Setter
    public static class Pagination {
        private String mode = "page"; // "page" or "cursor"
        private Integer page = 0;
        private Integer pageSize = 20;
        private String cursor;
    }
}
