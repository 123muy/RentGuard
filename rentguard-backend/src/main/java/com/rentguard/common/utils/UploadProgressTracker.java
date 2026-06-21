package com.rentguard.common.utils;

import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Upload Progress Tracker
 * Track file upload progress for WebSocket push
 */
@Component
public class UploadProgressTracker {

    public enum Status {
        UPLOADING,
        COMPLETED,
        FAILED
    }

    @Data
    public static class ProgressInfo {
        private String uploadId;
        private int progress;
        private String message;
        private Status status;
        private Long fileId;
    }

    private final Map<String, ProgressInfo> progressMap = new ConcurrentHashMap<>();

    public void createProgress(String uploadId) {
        ProgressInfo info = new ProgressInfo();
        info.setUploadId(uploadId);
        info.setProgress(0);
        info.setStatus(Status.UPLOADING);
        progressMap.put(uploadId, info);
    }

    public void updateProgress(String uploadId, int progress, String message) {
        ProgressInfo info = progressMap.get(uploadId);
        if (info != null) {
            info.setProgress(progress);
            info.setMessage(message);
        }
    }

    public void markCompleted(String uploadId, Long fileId) {
        ProgressInfo info = progressMap.get(uploadId);
        if (info != null) {
            info.setProgress(100);
            info.setStatus(Status.COMPLETED);
            info.setFileId(fileId);
            info.setMessage("上传完成");
        }
    }

    public void markFailed(String uploadId, String message) {
        ProgressInfo info = progressMap.get(uploadId);
        if (info != null) {
            info.setStatus(Status.FAILED);
            info.setMessage(message);
        }
    }

    public ProgressInfo getProgress(String uploadId) {
        return progressMap.get(uploadId);
    }

    public void removeProgress(String uploadId) {
        progressMap.remove(uploadId);
    }
}