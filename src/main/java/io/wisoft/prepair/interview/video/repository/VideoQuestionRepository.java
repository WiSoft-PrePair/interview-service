package io.wisoft.prepair.interview.video.repository;

import io.wisoft.prepair.interview.video.entity.VideoQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VideoQuestionRepository extends JpaRepository<VideoQuestion, UUID> {

    // 세트 질문 | 세트 번호의 질문을 순서대로
    @Query("""
            SELECT q
            FROM VideoQuestion q
            WHERE q.setNo = :setNo
            ORDER BY q.seq
            """)
    List<VideoQuestion> findBySetNo(@Param("setNo") int setNo);

    // 세트 질문 하나 | 세트 번호와 순번이 같은 질문
    @Query("""
            SELECT q
            FROM VideoQuestion q
            WHERE q.setNo = :setNo
                AND q.seq = :seq
            """)
    Optional<VideoQuestion> findBySetNoAndSeq(@Param("setNo") int setNo,
                                              @Param("seq") int seq);

    // 세트별 첫 질문 | 모든 세트의 1번 질문
    @Query("""
            SELECT q
            FROM VideoQuestion q
            WHERE q.seq = 1
            """)
    List<VideoQuestion> findFirstInSets();
}
