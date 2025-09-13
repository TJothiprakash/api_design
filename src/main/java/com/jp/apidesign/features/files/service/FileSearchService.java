package com.jp.apidesign.features.files.service;

import com.jp.apidesign.features.files.dto.FileSearchRequest;
import com.jp.apidesign.features.files.entity.FileItem;
import com.jp.apidesign.features.files.repository.FileItemRepository;
import com.jp.apidesign.features.files.utils.CsvUtils;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import jakarta.persistence.criteria.Predicate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FileSearchService {

    private final FileItemRepository repository;
    private static final int MAX_PAGE_SIZE = 100;

    public FileSearchService(FileItemRepository repository) {
        this.repository = repository;
    }

    public Mono<ResponseEntity<?>> searchFiles(FileSearchRequest request, ServerHttpRequest httpRequest, MediaType accept) {
        try {
            FileSearchRequest.Pagination pg = Optional.ofNullable(request.getPagination())
                    .orElse(new FileSearchRequest.Pagination());

            int page = Math.max(0, pg.getPage());
            int pageSize = Math.min(Optional.ofNullable(pg.getPageSize()).orElse(20), MAX_PAGE_SIZE);

            Pageable pageable = buildPageable(request.getSort(), page, pageSize);
            Specification<FileItem> spec = buildSpecification(request.getFilters());

            Page<FileItem> results = repository.findAll(spec, pageable);
            List<Map<String, Object>> data = projectFields(results.getContent(), request.getFields());

            // CSV branch
            if (accept != null && MediaType.valueOf("text/csv").isCompatibleWith(accept)) {
                String csv = CsvUtils.toCsv(data);
                return Mono.just(ResponseEntity.ok()
                        .contentType(MediaType.valueOf("text/csv"))
                        .body(csv));
            }

            // JSON branch
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("data", data);

            if ("page".equalsIgnoreCase(pg.getMode())) {
                Map<String, Object> pageMap = new LinkedHashMap<>();
                pageMap.put("page", page);
                pageMap.put("pageSize", pageSize);
                pageMap.put("totalPages", results.getTotalPages());
                pageMap.put("totalItems", results.getTotalElements());
                response.put("page", pageMap);
            } else if ("cursor".equalsIgnoreCase(pg.getMode())) {
                List<FileItem> content = results.getContent();
                String nextCursor = content.isEmpty() ? null : String.valueOf(content.get(content.size() - 1).getId());
                String prevCursor = content.isEmpty() ? null : String.valueOf(content.get(0).getId());

                Map<String, Object> cursorMap = new LinkedHashMap<>();
                cursorMap.put("next", nextCursor);
                cursorMap.put("prev", prevCursor);
                response.put("cursor", cursorMap);
            }

            Map<String, Object> metaMap = new LinkedHashMap<>();
            metaMap.put("filters", request.getFilters());
            metaMap.put("sort", request.getSort());
            metaMap.put("fields", request.getFields());
            response.put("meta", metaMap);

            return Mono.just(ResponseEntity.ok()
                    .contentType(accept != null ? accept : MediaType.APPLICATION_JSON)
                    .body(response));

        } catch (Exception ex) {
            return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("error", ex.getMessage())));
        }
    }

    private Pageable buildPageable(List<String> sortFields, int page, int pageSize) {
        if (sortFields == null || sortFields.isEmpty()) return PageRequest.of(page, pageSize);
        List<Sort.Order> orders = sortFields.stream()
                .map(s -> s.startsWith("-") ? new Sort.Order(Sort.Direction.DESC, s.substring(1)) : new Sort.Order(Sort.Direction.ASC, s))
                .collect(Collectors.toList());
        return PageRequest.of(page, pageSize, Sort.by(orders));
    }

    private Specification<FileItem> buildSpecification(FileSearchRequest.Filters filters) {
        return (root, query, cb) -> {
            if (filters == null) return cb.conjunction();
            List<Predicate> predicates = new ArrayList<>();
            if (filters.getNameContains() != null)
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + filters.getNameContains().toLowerCase() + "%"));
            if (filters.getMinSize() != null)
                predicates.add(cb.ge(root.get("size"), filters.getMinSize()));
            if (filters.getMaxSize() != null)
                predicates.add(cb.le(root.get("size"), filters.getMaxSize()));
            if (filters.getTags() != null && !filters.getTags().isEmpty())
                predicates.add(root.join("tags").in(filters.getTags()));
            if (filters.getOwnerIds() != null && !filters.getOwnerIds().isEmpty())
                predicates.add(root.get("ownerId").in(filters.getOwnerIds()));
            if (filters.getCreatedFrom() != null)
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), filters.getCreatedFrom()));
            if (filters.getCreatedTo() != null)
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), filters.getCreatedTo()));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private List<Map<String, Object>> projectFields(List<FileItem> files, List<String> fields) {
        return files.stream().map(f -> {
            Map<String, Object> map = new LinkedHashMap<>();
            if (fields == null || fields.isEmpty() || fields.contains("id")) map.put("id", f.getId());
            if (fields == null || fields.isEmpty() || fields.contains("name")) map.put("name", f.getName());
            if (fields == null || fields.isEmpty() || fields.contains("size")) map.put("size", f.getSize());
            if (fields == null || fields.isEmpty() || fields.contains("checksum")) map.put("checksum", f.getChecksum());
            if (fields == null || fields.isEmpty() || fields.contains("createdAt"))
                map.put("createdAt", f.getCreatedAt());
            if (fields == null || fields.isEmpty() || fields.contains("type")) map.put("type", f.getType());
            if (fields == null || fields.isEmpty() || fields.contains("tags"))
                map.put("tags", f.getTags() != null ? new ArrayList<>(f.getTags()) : Collections.emptyList());
            if (fields == null || fields.isEmpty() || fields.contains("ownerId")) map.put("ownerId", f.getOwnerId());
            return map;
        }).collect(Collectors.toList());
    }
}
