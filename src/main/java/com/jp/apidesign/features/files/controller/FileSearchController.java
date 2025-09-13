package com.jp.apidesign.features.files.controller;

import com.jp.apidesign.features.files.dto.FileSearchRequest;
import com.jp.apidesign.features.files.service.FileSearchService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/v1/files")
public class FileSearchController {

    private final FileSearchService service;

    public FileSearchController(FileSearchService service) {
        this.service = service;
    }

    @PostMapping(value = "/search", consumes = {MediaType.APPLICATION_JSON_VALUE})
    public Mono<ResponseEntity<?>> searchFilesJson(@RequestBody FileSearchRequest request,
                                                   ServerHttpRequest httpRequest,
                                                   @RequestHeader(name = "Accept", required = false) String acceptHeader) {
        MediaType accept = acceptHeader != null && acceptHeader.equalsIgnoreCase("text/csv")
                ? MediaType.valueOf("text/csv") : MediaType.APPLICATION_JSON;
        return service.searchFiles(request, httpRequest, accept);
    }
}
