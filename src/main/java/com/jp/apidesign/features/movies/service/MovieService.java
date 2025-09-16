package com.jp.apidesign.features.movies.service;

import com.jp.apidesign.features.movies.entity.*;
import com.jp.apidesign.features.movies.entity.Movie;
import com.jp.apidesign.features.movies.entity.MovieFilter;
import com.jp.apidesign.features.movies.entity.MovieSearchRequest;
import com.jp.apidesign.features.movies.entity.PagedResponse;
import com.jp.apidesign.features.movies.exception.BadRequestException;
import com.jp.apidesign.features.movies.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository repo;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("name","createdAt","size");

    public MovieService(MovieRepository repo){ this.repo = repo; }

    public PagedResponse<Movie> searchMovies(MovieSearchRequest req, List<String> csvIds){
        validateRequest(req, csvIds);

        List<Movie> movies = repo.findAll();

        List<Movie> filtered = movies.stream()
                .filter(m -> csvIds==null || csvIds.contains(m.getId()))
                .filter(m -> filterMovie(m, req.getFilter()))
                .collect(Collectors.toList());

        if(req.getSort()!=null){
            Comparator<Movie> comparator = null;
            for(String s:req.getSort()){
                String[] parts = s.split(",");
                String field = parts[0];
                String dir = parts.length>1?parts[1]:"asc";
                Comparator<Movie> cmp = getComparator(field, dir);
                comparator = comparator==null? cmp: comparator.thenComparing(cmp);
            }
            filtered.sort(comparator);
        }

        int total = filtered.size();
        int from = Math.min(req.getPage()*req.getSize(), total);
        int to = Math.min(from + req.getSize(), total);
        List<Movie> content = filtered.subList(from,to);

        PagedResponse<Movie> resp = new PagedResponse<>();
        resp.setContent(content);
        resp.setPage(req.getPage());
        resp.setSize(req.getSize());
        resp.setTotalElements(total);
        resp.setTotalPages((int)Math.ceil((double)total/req.getSize()));
        resp.setSort(req.getSort());
        return resp;
    }

    private boolean filterMovie(Movie m, MovieFilter f){
        if(f==null) return true;
        if(f.getName()!=null && !m.getName().toLowerCase().contains(f.getName().toLowerCase())) return false;
        if(f.getContentType()!=null && !f.getContentType().contains(m.getContentType())) return false;
        if(f.getMinSize()!=null && m.getSize()<f.getMinSize()) return false;
        if(f.getMaxSize()!=null && m.getSize()>f.getMaxSize()) return false;
        if(f.getCreatedFrom()!=null && m.getCreatedAt().isBefore(f.getCreatedFrom())) return false;
        if(f.getCreatedTo()!=null && m.getCreatedAt().isAfter(f.getCreatedTo())) return false;
        if(f.getTags()!=null && !f.getTags().isEmpty()){
            if("ALL".equalsIgnoreCase(f.getTagsMode()) && !m.getTags().containsAll(f.getTags())) return false;
            if("ANY".equalsIgnoreCase(f.getTagsMode()) && Collections.disjoint(m.getTags(), f.getTags())) return false;
        }
        return true;
    }

    private Comparator<Movie> getComparator(String field, String dir){
        Comparator<Movie> cmp;
        switch(field){
            case "name": cmp = Comparator.comparing(Movie::getName); break;
            case "size": cmp = Comparator.comparingLong(Movie::getSize); break;
            case "createdAt": cmp = Comparator.comparing(Movie::getCreatedAt); break;
            default: throw new BadRequestException("Invalid sort field: "+field);
        }
        return "desc".equalsIgnoreCase(dir)? cmp.reversed():cmp;
    }

    private void validateRequest(MovieSearchRequest req, List<String> csvIds){
        if(req.getPage()<0) throw new BadRequestException("page must be >= 0");
        if(req.getSize()<1 || req.getSize()>200) throw new BadRequestException("size must be 1-200");
        if(req.getSort()!=null){
            for(String s:req.getSort()){
                String f = s.split(",")[0];
                if(!ALLOWED_SORT_FIELDS.contains(f)) throw new BadRequestException("Invalid sort field: "+f);
            }
        }
        if(csvIds!=null && csvIds.size()>10000) throw new BadRequestException("CSV max 10k IDs");
    }
}
