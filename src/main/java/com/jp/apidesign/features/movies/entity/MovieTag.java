package com.jp.apidesign.features.movies.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "movie_tags")
public class MovieTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @Column(nullable = false)
    private String tag;

    public MovieTag() {}

    public MovieTag(Movie movie, String tag) {
        this.movie = movie;
        this.tag = tag;
    }

    // getters & setters
}
