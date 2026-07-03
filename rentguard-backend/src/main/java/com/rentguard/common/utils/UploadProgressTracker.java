package com.rentguard.common.utils;

import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 文件上传进度追踪工具类
 * 配合WebSocket实现前端实时展示文件上传百分比
 * 采用线程安全ConcurrentHashMap在内存中临时存储每条文件上传任务的进度信息
 */
@Component
public class UploadProgressTracker {

    /**
     * 文件上传状态枚举
     */
    public enum Status {
        UPLOADING,   // 上传进行中
        COMPLETED,   // 上传成功完成
        FAILED       // 上传失败
    }

    /**
     * 单条上传任务进度信息实体
     */
    @Data
    public static class ProgressInfo {
        private String uploadId;    // 上传任务唯一标识（前端生成UUID，区分不同文件）
        private int progress;       // 上传进度 0 ~ 100 整数
        private String message;     // 进度提示文案（上传中/成功/失败原因）
        private Status status;      // 上传状态：UPLOADING/COMPLETED/FAILED
        private Long fileId;        // 上传成功后，存入数据库的文件记录主键ID
    }

    /**
     * 内存存储容器：存放所有上传任务进度
     * ConcurrentHashMap 线程安全，支持多文件并发上传无冲突
     * key = 上传唯一ID uploadId
     * value = 对应文件完整进度信息 ProgressInfo
     */
    private final Map<String, ProgressInfo> progressMap = new ConcurrentHashMap<>();

    /**
     * 新建一条上传进度记录（文件开始上传时调用）
     * 初始化进度0，状态标记为上传中
     * @param uploadId 本次上传唯一标识
     */
    public void createProgress(String uploadId) {
        ProgressInfo info = new ProgressInfo();
        info.setUploadId(uploadId);
        info.setProgress(0);
        info.setStatus(Status.UPLOADING);
        progressMap.put(uploadId, info);
    }

    /**
     * 更新当前文件上传进度（分片上传每接收一块分片调用一次）
     * @param uploadId 上传唯一标识
     * @param progress 当前百分比 0~100
     * @param message 进度提示文字
     */
    public void updateProgress(String uploadId, int progress, String message) {
        ProgressInfo info = progressMap.get(uploadId);
        if (info != null) {
            info.setProgress(progress);
            info.setMessage(message);
        }
    }

    /**
     * 标记上传任务为完成（文件全部分片接收、云端存储入库成功后调用）
     * 进度强制100%，存入数据库文件ID，状态改为完成
     * @param uploadId 上传唯一标识
     * @param fileId 数据库保存后的文件主键
     */
    public void markCompleted(String uploadId, Long fileId) {
        ProgressInfo info = progressMap.get(uploadId);
        if (info != null) {
            info.setProgress(100);
            info.setStatus(Status.COMPLETED);
            info.setFileId(fileId);
            info.setMessage("上传完成");
        }
    }

    /**
     * 标记上传任务失败（文件IO异常、超限、存储报错时调用）
     * @param uploadId 上传唯一标识
     * @param message 失败原因提示
     */
    public void markFailed(String uploadId, String message) {
        ProgressInfo info = progressMap.get(uploadId);
        if (info != null) {
            info.setStatus(Status.FAILED);
            info.setMessage(message);
        }
    }

    /**
     * 根据上传ID查询当前进度信息
     * WebSocket接口调用，查询后推送数据给前端
     * @param uploadId 上传唯一标识
     * @return 完整进度实体，无记录返回null
     */
    public ProgressInfo getProgress(String uploadId) {
        return progressMap.get(uploadId);
    }

    /**
     * 删除上传进度记录，释放内存
     * 上传完成/失败一段时间后定时清理，避免内存持续堆积
     * @param uploadId 上传唯一标识
     */
    public void removeProgress(String uploadId) {
        progressMap.remove(uploadId);
    }
}