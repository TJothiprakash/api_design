package com.jp.apidesign.features.files.controller;

import com.jp.apidesign.features.files.service.FileItemService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/files")
public class FileItemController {

    private final FileItemService service;

    public FileItemController(FileItemService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<?> listFiles(ServerHttpRequest request,
                                       @RequestParam Map<String, String> params,
                                       @RequestHeader HttpHeaders headers) {
        return service.handleListFiles(params, headers, request).block();
    }
}
