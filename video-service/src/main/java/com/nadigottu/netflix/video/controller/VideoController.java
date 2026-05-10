package com.nadigottu.netflix.video.controller;

import com.nadigottu.netflix.video.service.VideoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/videos")
@Slf4j
@RequiredArgsConstructor
public class VideoController {
    private final VideoService videoService;

    /**
     * upload video file for a movie
     * Accepts multipart file upload
     *
     * POST /api/v1/videos/upload/{movieId}
     *
     * @param movieId
     * @param file
     * @return String
     */

    @PostMapping("/upload/{movieId}")
    public ResponseEntity<String> uploadVideo(@PathVariable String movieId, @RequestParam MultipartFile file) throws IOException {
        log.info("video upload request for movie : {}, file size MB: {}", movieId, file.getSize() /( 1024 * 1024));
        if(file.isEmpty()) {
            return ResponseEntity.badRequest().body("file is empty");
        }
        String videoKey = videoService.uploadVideo(movieId, file);
        return ResponseEntity.ok("Video upload successfuly! Key: {}" + videoKey + " -  encoding started automatically via kafka");
    }
}
