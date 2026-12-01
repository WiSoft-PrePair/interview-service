package io.wisoft.prepair.interview.answer.entity;

import io.wisoft.prepair.interview.common.support.BaseTimeEntity;
import io.wisoft.prepair.interview.question.entity.Question;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Entity
@Getter
@Table(name = "answer")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Answer extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String answer;

    @Embedded
    private Feedback feedback;

    public Answer(Question question, String answer, Feedback feedback) {
        this.question = question;
        this.answer = answer;
        this.feedback = feedback;
    }
}
