package com.nadigottu.netflix.video.service;

import com.nadigottu.netflix.video.event.VideoUploadedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.io.IOException;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class VideoService {
    private final S3Client s3Client;
    private final KafkaTemplate<String, VideoUploadedEvent> kafkaTemplate;

    @Value("${aws.s3.bucket.name}")
    private String bucketName;

    private static final String VIDEO_UPLOADED_TOPIC = "video.uploaded";


    /**
     * Upload video to AWS s3 and publish {@code VideoUploadedEvent} to kafka
     * <p>
     * FLOW
     * <p>
     * 1. Receive Multipart video file
     * 2. Generate unique S3 key
     * 3. publish to S3
     * 4. Publish VideoUploadedEvent to kafka
     * 5. Encoding service picks up and start FFmpeg encoding
     *
     * @param movieId
     * @param file
     * @return String
     */
    public String uploadVideo(String movieId, MultipartFile file) throws IOException {
        log.info("starting video upload for movie: {} file: {}", movieId, file.getOriginalFilename());
        // 1. Generate unique S3 key for raw video
        // Format: raw/{movieId}/uuid_filename
        String videoKey = "raw/" + movieId + "/" + UUID.randomUUID() + "/" + file.getOriginalFilename();
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(videoKey)
                .contentType(file.getContentType())
                .contentLength(file.getSize())
                .build();
        PutObjectResponse putObjectResponse = s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        log.info("video uploaded for movie: {} key: {}", movieId, videoKey);

        // publish event to kafka
        // encoding service will consume this and start FFmpeg processing
        VideoUploadedEvent event = VideoUploadedEvent.builder()
                .movieId(movieId)
                .videoKey(videoKey)
                .bucketName(bucketName)
                .originalFileName(file.getOriginalFilename())
                .fileSizeInBytes(file.getSize())
                .build();

        kafkaTemplate.send(VIDEO_UPLOADED_TOPIC, movieId, event);
        log.info("VideoUploadedEvent published for movie: {}", movieId);
        return videoKey;
    }
}
