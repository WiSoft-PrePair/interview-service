package io.wisoft.prepair.interview.video.repository;

import io.wisoft.prepair.interview.video.entity.VideoQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface VideoQuestionRepository extends JpaRepository<VideoQuestion, UUID> {

    // 세트 질문 | 세트 번호의 질문을 순서대로
    @Query("""
            SELECT q
            FROM VideoQuestion q
            WHERE q.setNo = :setNo
            ORDER BY q.seq
            """)
    List<VideoQuestion> findSet(@Param("setNo") int setNo);
}
