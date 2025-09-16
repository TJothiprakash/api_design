package com.jp.apidesign.features.movies.controller;

import com.jp.apidesign.features.movies.entity.Movie;
import com.jp.apidesign.features.movies.entity.MovieFilter;
import com.jp.apidesign.features.movies.entity.MovieSearchRequest;
import com.jp.apidesign.features.movies.entity.PagedResponse;
import com.jp.apidesign.features.movies.service.MovieService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v1/movies")
public class MovieController {

    private final MovieService service;

    public MovieController(MovieService service){ this.service = service; }

    @PostMapping(value="/search", consumes = {MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            MediaType.MULTIPART_FORM_DATA_VALUE
    ,   "application/x-ndjson" })
    public Object searchMovies(@RequestPart(required = false) MultipartFile ids,
                               @RequestPart(required = false) MovieSearchRequest request,
                               @RequestParam(required = false) String q,
                               @RequestParam(required = false) Integer page,
                               @RequestParam(required = false) Integer size,
                               @RequestParam(required = false) List<String> sort,
                               @RequestHeader(name="Accept", defaultValue = MediaType.APPLICATION_JSON_VALUE) String accept
    ) throws Exception {

        List<String> csvIds = null;
        if(ids!=null){
            try(BufferedReader br = new BufferedReader(new InputStreamReader(ids.getInputStream(), StandardCharsets.UTF_8))){
                csvIds = br.lines().collect(Collectors.toList());
            }
        }

        if(request==null) request = new MovieSearchRequest();
        if(q!=null){
            MovieFilter f = new MovieFilter();
            f.setName(q);
            request.setFilter(f);
        }
        if(page!=null) request.setPage(page);
        if(size!=null) request.setSize(size);
        if(sort!=null) request.setSort(sort);

        PagedResponse<Movie> resp = service.searchMovies(request,csvIds);

        if(accept.contains("ndjson")){
            return resp.getContent().stream();
        }
        return resp;
    }
}
