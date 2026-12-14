package io.wisoft.prepair.interview.video.controller;

import io.wisoft.prepair.interview.video.service.progress.VideoAssigner;
import io.wisoft.prepair.interview.video.service.progress.VideoUploader;
import io.wisoft.prepair.interview.video.service.progress.VideoSubmitter;
import io.wisoft.prepair.interview.video.service.progress.VideoCloser;
import io.wisoft.prepair.interview.video.service.VideoService;
import io.wisoft.prepair.interview.common.response.ApiResponse;
import io.wisoft.prepair.interview.common.response.CursorResponse;
import io.wisoft.prepair.interview.video.dto.request.VideoCursorRequest;
import io.wisoft.prepair.interview.video.dto.request.VideoAssignRequest;
import io.wisoft.prepair.interview.video.dto.request.VideoUploadRequest;
import io.wisoft.prepair.interview.video.dto.response.*;
import io.wisoft.prepair.interview.video.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/interviews/videos")
public class VideoController {

    private final VideoAssigner videoAssigner;
    private final VideoService videoService;
    private final VideoUploader videoUploader;
    private final VideoSubmitter videoSubmitter;
    private final VideoCloser videoCloser;

    @PostMapping
    public ResponseEntity<ApiResponse<VideoAssignResponse>> assignQuestion(
            @RequestHeader("X-User-Id") UUID memberId,
            @Valid @RequestBody VideoAssignRequest request
    ) {
        VideoAssignResponse data = videoAssigner.assignQuestion(memberId, request.setNo());
        ApiResponse<VideoAssignResponse> response = ApiResponse.of(data, "화상 면접을 시작했습니다.");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CursorResponse<VideoSessionPreview>>> getSessions(
            @RequestHeader("X-User-Id") UUID memberId,
            @Valid @ModelAttribute VideoCursorRequest request
    ) {
        CursorResponse<VideoSessionPreview> data = videoService.getSessions(memberId, request);
        ApiResponse<CursorResponse<VideoSessionPreview>> response = ApiResponse.of(data, "화상 면접 목록을 조회했습니다.");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/quota")
    public ResponseEntity<ApiResponse<VideoQuota>> getQuota(
            @RequestHeader("X-User-Id") UUID memberId
    ) {
        VideoQuota data = videoService.getQuota(memberId);
        ApiResponse<VideoQuota> response = ApiResponse.of(data, "오늘 남은 횟수를 조회했습니다.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{sessionId}/answers/{seq}/upload-url")
    public ResponseEntity<ApiResponse<VideoUploadResponse>> issueUploadUrl(
            @RequestHeader("X-User-Id") UUID memberId,
            @PathVariable UUID sessionId,
            @PathVariable @Min(1) @Max(5) int seq,
            @Valid @RequestBody VideoUploadRequest request
    ) {
        VideoUploadResponse data = videoUploader.issueUploadUrl(memberId, sessionId, seq, request.audioType(), request.videoType());
        ApiResponse<VideoUploadResponse> response = ApiResponse.of(data, "업로드 주소를 발급했습니다.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{sessionId}/answers/{seq}")
    public ResponseEntity<ApiResponse<VideoAnswerResponse>> submitAnswer(
            @RequestHeader("X-User-Id") UUID memberId,
            @PathVariable UUID sessionId,
            @PathVariable @Min(1) @Max(5) int seq
    ) {
        VideoAnswerResponse data = videoSubmitter.submitAnswer(memberId, sessionId, seq);
        ApiResponse<VideoAnswerResponse> response = ApiResponse.of(data, "화상 면접 답변을 제출했습니다.");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{sessionId}/close")
    public ResponseEntity<ApiResponse<VideoCloseResponse>> closeSession(
            @RequestHeader("X-User-Id") UUID memberId,
            @PathVariable UUID sessionId
    ) {
        VideoCloseResponse data = videoCloser.closeSession(memberId, sessionId);
        ApiResponse<VideoCloseResponse> response = ApiResponse.of(data, "화상 면접을 종료했습니다.");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{sessionId}/report")
    public ResponseEntity<ApiResponse<VideoReportResponse>> getReport(
            @RequestHeader("X-User-Id") UUID memberId,
            @PathVariable UUID sessionId
    ) {
        VideoReportResponse data = videoService.getReport(memberId, sessionId);
        ApiResponse<VideoReportResponse> response = ApiResponse.of(data, "화상 면접 리포트를 조회했습니다.");
        return ResponseEntity.ok(response);
    }
}
