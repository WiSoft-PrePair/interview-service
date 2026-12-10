package io.wisoft.prepair.interview.video.repository;

import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.enums.VideoAnswerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface VideoAnswerRepository extends JpaRepository<VideoAnswer, UUID> {

    // 상태 변경 | 분석 결과에 따라 DONE·FAILED로
    @Modifying
    @Query("""
            UPDATE VideoAnswer a
            SET a.status = :status,
                a.updatedAt = :now
            WHERE a.id = :answerId
            """)
    void markStatus(@Param("answerId") UUID answerId,
                    @Param("status") VideoAnswerStatus status,
                    @Param("now") Instant now);

    @Query("""
            SELECT a
            FROM VideoAnswer a
            JOIN FETCH a.videoSession
            WHERE a.id = :answerId
            """)
    Optional<VideoAnswer> findWithSession(@Param("answerId") UUID answerId);
}
