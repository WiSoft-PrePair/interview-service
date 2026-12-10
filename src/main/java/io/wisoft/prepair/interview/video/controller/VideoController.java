package io.wisoft.prepair.interview.video.controller;

import io.wisoft.prepair.interview.common.response.ApiResponse;
import io.wisoft.prepair.interview.video.dto.request.VideoAssignRequest;
import io.wisoft.prepair.interview.video.dto.request.VideoUploadRequest;
import io.wisoft.prepair.interview.video.dto.response.VideoAnswerResponse;
import io.wisoft.prepair.interview.video.dto.response.VideoAssignResponse;
import io.wisoft.prepair.interview.video.dto.response.VideoQuota;
import io.wisoft.prepair.interview.video.dto.response.VideoUploadResponse;
import io.wisoft.prepair.interview.video.service.VideoAssigner;
import io.wisoft.prepair.interview.video.service.VideoService;
import io.wisoft.prepair.interview.video.service.VideoSubmitter;
import io.wisoft.prepair.interview.video.service.VideoUploader;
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

    @PostMapping
    public ResponseEntity<ApiResponse<VideoAssignResponse>> assign(
            @RequestHeader("X-User-Id") UUID memberId,
            @Valid @RequestBody VideoAssignRequest request
    ) {
        VideoAssignResponse data = videoAssigner.assign(memberId, request.setNo());
        ApiResponse<VideoAssignResponse> response = ApiResponse.of(data, "화상 면접을 시작했습니다.");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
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
        VideoUploadResponse data = videoUploader.issue(memberId, sessionId, seq, request.audioType(), request.videoType());
        ApiResponse<VideoUploadResponse> response = ApiResponse.of(data, "업로드 주소를 발급했습니다.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{sessionId}/answers/{seq}")
    public ResponseEntity<ApiResponse<VideoAnswerResponse>> submit(
            @RequestHeader("X-User-Id") UUID memberId,
            @PathVariable UUID sessionId,
            @PathVariable @Min(1) @Max(5) int seq
    ) {
        VideoAnswerResponse data = videoSubmitter.submit(memberId, sessionId, seq);
        ApiResponse<VideoAnswerResponse> response = ApiResponse.of(data, "화상 면접 답변을 제출했습니다.");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
