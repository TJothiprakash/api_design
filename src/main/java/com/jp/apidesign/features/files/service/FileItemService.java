package com.jp.apidesign.features.files.service;

import com.jp.apidesign.features.files.entity.FileItem;
import com.jp.apidesign.features.files.repository.FileItemRepository;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.*;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FileItemService {

    private final FileItemRepository repository;

    public FileItemService(FileItemRepository repository) {
        this.repository = repository;
    }

    public Mono<ResponseEntity<?>> handleListFiles(Map<String, String> params,HttpHeaders headers,
                                                   ServerHttpRequest request) {

        try {
            // --- Pagination & Sorting ---
            int page = Integer.parseInt(params.getOrDefault("page", "0"));
            int size = Integer.parseInt(params.getOrDefault("size", "20"));
            if (page < 0 || size < 1 || size > 200) {
                return Mono.just(ResponseEntity.badRequest().body("Invalid pagination params"));
            }

            String sortParam = params.getOrDefault("sort", "createdAt,desc");
            Sort sort = parseSort(sortParam);
            Pageable pageable = PageRequest.of(page, size, sort);

            // --- Raw download ---
            String format = params.getOrDefault("format", "json");
            if ("raw".equalsIgnoreCase(format) && params.containsKey("id")) {
                long fileId = Long.parseLong(params.get("id"));
                return handleRawDownload(fileId, request);
            }

            // --- Filtering & Searching ---
            Specification<FileItem> spec = buildSpecification(params);
            Page<FileItem> result = repository.findAll(spec, pageable);

            // --- ETag ---
            String etag = generateEtag(result.getContent(), params);
            if (request.getHeaders().getIfNoneMatch().contains(etag)) {
                return Mono.just(ResponseEntity.status(HttpStatus.NOT_MODIFIED).eTag(etag).build());
            }

            // --- Field projection ---
            List<Map<String, Object>> items = result.getContent().stream()
                    .map(file -> projectFields(file, params.get("fields")))
                    .collect(Collectors.toList());

            // --- Response body ---
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("page", Map.of("number", page, "size", size, "totalElements", result.getTotalElements()));
            body.put("items", items);

            if ("true".equalsIgnoreCase(params.getOrDefault("summary", "false"))) {
                body.put("summary", getSummary(result.getContent()));
            }

            MediaType responseType = "ndjson".equalsIgnoreCase(format)
                    ? MediaType.valueOf("application/x-ndjson")
                    : MediaType.APPLICATION_JSON;

            return Mono.just(ResponseEntity.ok()
                    .eTag(etag)
                    .contentType(responseType)
                    .body(body));

        } catch (Exception e) {
            return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage()));
        }
    }

    // --- Specification builder ---
    private Specification<FileItem> buildSpecification(Map<String, String> params) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Owner filter
            if (params.containsKey("ownerId")) {
                int ownerId = Integer.parseInt(params.get("ownerId"));
                predicates.add(cb.equal(root.get("ownerId"), ownerId));
            }

            // Type filter
            if (params.containsKey("type")) {
                predicates.add(cb.equal(root.get("type"), params.get("type")));
            }

            // Min/Max size
            if (params.containsKey("minSize")) {
                long minSize = Long.parseLong(params.get("minSize"));
                predicates.add(cb.ge(root.get("size"), minSize));
            }
            if (params.containsKey("maxSize")) {
                long maxSize = Long.parseLong(params.get("maxSize"));
                predicates.add(cb.le(root.get("size"), maxSize));
            }

            // Date filtering
            if (params.containsKey("uploadedAfter")) {
                Instant instant = Instant.parse(params.get("uploadedAfter"));
                LocalDateTime dt = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), dt));
            }
            if (params.containsKey("uploadedBefore")) {
                Instant instant = Instant.parse(params.get("uploadedBefore"));
                LocalDateTime dt = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), dt));
            }

            // Full-text search (name contains query)
            if (params.containsKey("q")) {
                String q = params.get("q").toLowerCase();
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + q + "%"));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    // --- Field projection ---
    private Map<String, Object> projectFields(FileItem file, String fieldsParam) {
        if (fieldsParam == null || fieldsParam.isEmpty()) {
            return Map.of(
                    "id", file.getId(),
                    "name", file.getName(),
                    "type", file.getType(),
                    "size", file.getSize(),
                    "checksum", file.getChecksum(),
                    "ownerId", file.getOwnerId(),
                    "createdAt", file.getCreatedAt()
            );
        }

        Set<String> fields = Arrays.stream(fieldsParam.split(",")).map(String::trim).collect(Collectors.toSet());
        Map<String, Object> map = new LinkedHashMap<>();
        if (fields.contains("id")) map.put("id", file.getId());
        if (fields.contains("name")) map.put("name", file.getName());
        if (fields.contains("type")) map.put("type", file.getType());
        if (fields.contains("size")) map.put("size", file.getSize());
        if (fields.contains("checksum")) map.put("checksum", file.getChecksum());
        if (fields.contains("ownerId")) map.put("ownerId", file.getOwnerId());
        if (fields.contains("createdAt")) map.put("createdAt", file.getCreatedAt());
        return map;
    }

    // --- Summary aggregation ---
    private Map<String, Object> getSummary(List<FileItem> items) {
        long totalBytes = items.stream().mapToLong(FileItem::getSize).sum();
        return Map.of("totalCount", items.size(), "totalBytes", totalBytes);
    }

    // --- ETag generation ---
    private String generateEtag(List<FileItem> items, Map<String, String> params) {
        return "\"" + Objects.hash(items.hashCode(), params.hashCode()) + "\"";
    }

    // --- Sort parsing ---
    private Sort parseSort(String sortParam) {
        List<Sort.Order> orders = Arrays.stream(sortParam.split(","))
                .map(s -> {
                    String[] parts = s.split(":|,");
                    String prop = parts[0];
                    Sort.Direction dir = (parts.length > 1 && parts[1].equalsIgnoreCase("desc"))
                            ? Sort.Direction.DESC : Sort.Direction.ASC;
                    return new Sort.Order(dir, prop);
                }).collect(Collectors.toList());
        return Sort.by(orders);
    }

    // --- Raw download placeholder ---
    private Mono<ResponseEntity<?>> handleRawDownload(long fileId, ServerHttpRequest request) {
        // TODO: implement byte-range support
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body("Raw download not implemented"));
    }
}
