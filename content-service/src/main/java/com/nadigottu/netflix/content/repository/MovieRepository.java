package com.nadigottu.netflix.content.repository;

import com.nadigottu.netflix.content.model.Genre;
import com.nadigottu.netflix.content.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Arrays;
import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, String> {
    List<Movie> findByGenre(Genre genre);

    List<Movie> findByTitleContaingIgnoreCase(String title);
}
