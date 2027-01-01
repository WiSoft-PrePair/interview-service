package io.wisoft.prepair.interview.question.service.pool;

import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.common.response.PageResponse;
import io.wisoft.prepair.interview.common.support.KeywordNormalizer;
import io.wisoft.prepair.interview.external.openai.client.OpenAiEmbeddingClient;
import io.wisoft.prepair.interview.question.dto.PoolQuestionCount;
import io.wisoft.prepair.interview.question.dto.TagCount;
import io.wisoft.prepair.interview.question.dto.request.AdminQuestionPageRequest;
import io.wisoft.prepair.interview.question.dto.response.PoolQuestionPreview;
import io.wisoft.prepair.interview.question.dto.response.TagCountResponse;
import io.wisoft.prepair.interview.question.entity.PoolQuestion;
import io.wisoft.prepair.interview.question.entity.enums.Job;
import io.wisoft.prepair.interview.question.entity.enums.PoolQuestionStatus;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminQuestionService {

    private final QuestionPoolReader poolReader;
    private final QuestionPoolWriter poolWriter;
    private final QuestionPoolGenerator poolGenerator;
    private final OpenAiEmbeddingClient embeddingClient;

    public void generate(Set<Job> jobs, Set<QuestionTag> tags, int countPerTag) {
        try {
            poolGenerator.execute(jobs, tags, countPerTag);
        } catch (TaskRejectedException e) {
            throw new BusinessException(ErrorCode.QUESTION_POOL_GENERATING, e);
        }
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void create(Job job, QuestionTag tag, String question) {
        poolReader.checkDuplicate(job, question);
        float[] embedding = embeddingClient.embed(List.of(question)).getFirst();
        poolWriter.saveManual(job, tag, question, embedding);
    }

    public PageResponse<PoolQuestionPreview> getQuestions(AdminQuestionPageRequest request) {
        PageRequest pageRequest = PageRequest.of(
                request.page() - 1,
                request.size(),
                Sort.by(request.direction(), "createdAt")
        );

        Page<PoolQuestion> questions = poolReader.getQuestions(
                request.job(),
                request.tag(),
                request.status(),
                KeywordNormalizer.normalize(request.keyword()),
                pageRequest
        );

        List<PoolQuestionPreview> contents = questions.getContent().stream()
                .map(PoolQuestionPreview::from)
                .toList();

        return PageResponse.of(contents, questions.getTotalElements());
    }

    @Transactional
    public void changeStatus(List<UUID> ids, PoolQuestionStatus status) {
        List<PoolQuestion> questions = poolReader.getQuestions(ids);
        questions.forEach(question -> question.changeStatus(status));
    }

    public TagCountResponse getTagCounts(AdminQuestionPageRequest request) {
        List<TagCount> tagCounts = poolReader.countByTag(
                request.job(),
                request.status(),
                KeywordNormalizer.normalize(request.keyword())
        );
        return TagCountResponse.from(tagCounts);
    }

    public List<PoolQuestionCount> getQuestionCounts() {
        return poolReader.countQuestions();
    }
}
