package io.wisoft.prepair.interview.video.entity;

import io.wisoft.prepair.interview.common.support.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Getter
@Table(name = "video_question",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_video_question_set_seq",
                columnNames = {"set_no", "seq"}
        )
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VideoQuestion extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "set_no", nullable = false)
    private Integer setNo;

    @Column(nullable = false)
    private Integer seq;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String question;

    public VideoQuestion(int setNo, int seq, String question) {
        this.setNo = setNo;
        this.seq = seq;
        this.question = question;
    }
}
