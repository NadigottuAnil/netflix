package com.nadigottu.netflix.content.service;

import com.nadigottu.netflix.content.dto.MovieRequest;
import com.nadigottu.netflix.content.dto.MovieResponse;
import com.nadigottu.netflix.content.model.Genre;
import com.nadigottu.netflix.content.model.Movie;
import com.nadigottu.netflix.content.model.VideoStatus;
import com.nadigottu.netflix.content.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ContentService {

    private final MovieRepository movieRepository;

    /**
     * add a new movie to catalog
     * video is not uploaded yet at this stage
     * @param movieRequest
     * @return MovieResponse
     */

    public MovieResponse addMovie(MovieRequest movieRequest) {
        log.info("adding new movie: {}", movieRequest.getTitle());
        Movie movie = toMovieEntity(movieRequest);
        Movie savedMovie = movieRepository.save(movie);
        log.info("movie added with id: {}", savedMovie.getId());
        return toMovieResponse(savedMovie);
    }


    /**
     * Get all movies
     * @return List<MovieResponse>
     */
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(ContentService::toMovieResponse)
                .toList();
    }

    /**
     * Get movies by genre
     * @param genre
     * @return List<MovieResponse>
     */
    public List<MovieResponse> getMoviesByGenre(Genre genre) {

        return movieRepository.findByGenre(genre)
                .stream()
                .map(ContentService::toMovieResponse)
                .toList();
    }


    /**
     * Get movie by ID
     * @param id
     * @return MovieResponse
     */
    public MovieResponse getMovieById(String id) {
        return movieRepository.findById(id)
                .map(ContentService::toMovieResponse)
                .orElseThrow(() ->  new RuntimeException("movie with id " + id + " not found"));

    }

    /**
     * Search movies by title
     * @param title
     * @return List<MovieResponse>
     */
    public List<MovieResponse> searchMovies(String title) {
        return movieRepository.findByTitleContaingIgnoreCase(title)
                .stream()
                .map(ContentService::toMovieResponse)
                .toList();
    }

    public void updateVideoKey(String movieId, String videoKey) {
        log.info("updating video key: {} for movieId: {}", videoKey, movieId);
        movieRepository.findById(movieId)
                .map(movie -> {
                    movie.setVideoKey(videoKey);
                    movie.setVideoStatus(VideoStatus.UPLOADED);
                    return movieRepository.save(movie);
                })
                .orElseThrow(() ->  new RuntimeException("movie with id " + movieId + " not found"));
    }

    public void updateHlsUrl(String movieId, String hlsUrl) {
        log.info("updating hls url: {} for movieId: {}", hlsUrl, movieId);
        movieRepository.findById(movieId)
                .map(movie -> {
                    movie.setHlsUrl(hlsUrl);
                    movie.setVideoStatus(VideoStatus.READY);
                    return movieRepository.save(movie);
                })
                .orElseThrow(() ->  new RuntimeException("movie with id " + movieId + " not found"));
        log.info("movie {} is now ready for streaming", movieId);
    }

    private static Movie toMovieEntity(MovieRequest movieRequest) {
        return Movie.builder()
                .title(movieRequest.getTitle())
                .description(movieRequest.getDescription())
                .genre(movieRequest.getGenre())
                .director(movieRequest.getDirector())
                .cast(movieRequest.getCast())
                .releaseYear(movieRequest.getReleaseYear())
                .rating(movieRequest.getRating())
                .thumbnailUrl(movieRequest.getThumbnailUrl())
                .durationInMinutes(movieRequest.getDurationInMinutes())
                .videoStatus(VideoStatus.PENDING)
                .build();
    }

    private static MovieResponse toMovieResponse(Movie movie) {
        return MovieResponse.builder()
                .id(movie.getId())
                .title(movie.getTitle())
                .description(movie.getDescription())
                .genre(movie.getGenre())
                .director(movie.getDirector())
                .cast(movie.getCast())
                .releaseYear(movie.getReleaseYear())
                .rating(movie.getRating())
                .thumbnailUrl(movie.getThumbnailUrl())
                .durationInMinutes(movie.getDurationInMinutes())
                .videoKey(movie.getVideoKey())
                .hlsUrl(movie.getHlsUrl())
                .videoStatus(movie.getVideoStatus())
                .createdAt(movie.getCreatedAt())
                .build();
    }


}
