package io.wisoft.prepair.interview.video.controller;

import io.wisoft.prepair.interview.common.response.ApiResponse;
import io.wisoft.prepair.interview.video.dto.request.VideoAssignRequest;
import io.wisoft.prepair.interview.video.dto.response.VideoAssignResponse;
import io.wisoft.prepair.interview.video.dto.response.VideoQuota;
import io.wisoft.prepair.interview.video.service.VideoAssigner;
import io.wisoft.prepair.interview.video.service.VideoService;
import jakarta.validation.Valid;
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
}
