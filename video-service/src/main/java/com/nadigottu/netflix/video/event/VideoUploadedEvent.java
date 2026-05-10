package com.nadigottu.netflix.video.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event published to kafka when a video is uploaded to S3
 * Encoding service consumes this to start FFmpeg encoding
 *
 * TOPIC: video.uploaded
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VideoUploadedEvent {

    private String movieId;
    private String videoKey;
    private String bucketName;
    private String originalFileName;
    private long fileSizeInBytes;

}
