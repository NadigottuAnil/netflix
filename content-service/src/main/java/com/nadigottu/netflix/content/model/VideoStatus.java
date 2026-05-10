package com.nadigottu.netflix.content.model;


/**
*
* Tracks the video processing lifecycle
* FLOW:
* PENDING -> UPLOADED -> ENCODING -> ENCODED -> READY
*                           -> FAILED
* */
public enum VideoStatus {
    PENDING, // movie added but not uploaded yet
    UPLOADED, // raw video uploaded to s3
    ENCODING, // FFmpeg is encoding the video
    ENCODED, // Encoding is complete
    FAILED,  // Encoding failed
    READY  // HLS playlist ready - can be streamed
}
