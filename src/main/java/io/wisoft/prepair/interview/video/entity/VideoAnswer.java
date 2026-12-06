package io.wisoft.prepair.interview.video.entity;

import io.wisoft.prepair.interview.video.entity.enums.VideoAnswerStatus;
import io.wisoft.prepair.interview.common.support.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Getter
@Table(name = "video_answer",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_video_answer_session_seq",
                columnNames = {"video_session_id", "seq"}
        )
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VideoAnswer extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "video_session_id", nullable = false)
    private VideoSession videoSession;

    @Column(nullable = false)
    private Integer seq;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String question;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VideoAnswerStatus status = VideoAnswerStatus.PENDING;

    public VideoAnswer(VideoSession videoSession, int seq, String question) {
        this.videoSession = videoSession;
        this.seq = seq;
        this.question = question;
    }
}
