package io.wisoft.prepair.interview.question.controller;

import io.wisoft.prepair.interview.common.response.ApiResponse;
import io.wisoft.prepair.interview.common.response.PageResponse;
import io.wisoft.prepair.interview.question.dto.PoolQuestionCount;
import io.wisoft.prepair.interview.question.dto.request.AdminQuestionPageRequest;
import io.wisoft.prepair.interview.question.dto.request.PoolQuestionCreateRequest;
import io.wisoft.prepair.interview.question.dto.request.PoolQuestionGenerateRequest;
import io.wisoft.prepair.interview.question.dto.request.PoolQuestionStatusChangeRequest;
import io.wisoft.prepair.interview.question.dto.response.PoolQuestionPreview;
import io.wisoft.prepair.interview.question.dto.response.TagCountResponse;
import io.wisoft.prepair.interview.question.service.pool.AdminQuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/interviews/admin")
public class AdminQuestionController {

    private final AdminQuestionService adminQuestionService;

    @PostMapping("/question-pool")
    public ResponseEntity<ApiResponse<Void>> generate(
            @Valid @RequestBody PoolQuestionGenerateRequest request
    ) {
        adminQuestionService.generate(request.jobs(), request.tags(), request.countPerTag());
        ApiResponse<Void> response = ApiResponse.of(null, "질문 풀 생성을 시작했습니다.");
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @PostMapping("/question-pool/questions")
    public ResponseEntity<ApiResponse<Void>> create(
            @Valid @RequestBody PoolQuestionCreateRequest request
    ) {
        adminQuestionService.create(request.job(), request.tag(), request.question());
        ApiResponse<Void> response = ApiResponse.of(null, "질문을 추가했습니다.");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/question-pool")
    public ResponseEntity<ApiResponse<PageResponse<PoolQuestionPreview>>> getQuestions(
            @Valid @ModelAttribute AdminQuestionPageRequest request
    ) {
        PageResponse<PoolQuestionPreview> data = adminQuestionService.getQuestions(request);
        ApiResponse<PageResponse<PoolQuestionPreview>> response = ApiResponse.of(data, "질문 목록을 조회했습니다.");
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/question-pool/status")
    public ResponseEntity<ApiResponse<Void>> changeStatus(
            @Valid @RequestBody PoolQuestionStatusChangeRequest request
    ) {
        adminQuestionService.changeStatus(request.ids(), request.status());
        ApiResponse<Void> response = ApiResponse.of(null, "질문 상태를 변경했습니다.");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/question-pool/tag-counts")
    public ResponseEntity<ApiResponse<TagCountResponse>> getTagCounts(
            @Valid @ModelAttribute AdminQuestionPageRequest request
    ) {
        TagCountResponse data = adminQuestionService.getTagCounts(request);
        ApiResponse<TagCountResponse> response = ApiResponse.of(data, "분류별 질문 수를 조회했습니다.");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/question-pool/counts")
    public ResponseEntity<ApiResponse<List<PoolQuestionCount>>> getQuestionCounts() {
        List<PoolQuestionCount> data = adminQuestionService.getQuestionCounts();
        ApiResponse<List<PoolQuestionCount>> response = ApiResponse.of(data, "질문 현황을 조회했습니다.");
        return ResponseEntity.ok(response);
    }
}
