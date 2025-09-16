package com.jp.apidesign.features.movies.entity;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class MovieSearchRequest {
    private MovieFilter filter;
    private int page = 0;
    private int size = 20;
    private List<String> sort;

    // getters & setters
}
