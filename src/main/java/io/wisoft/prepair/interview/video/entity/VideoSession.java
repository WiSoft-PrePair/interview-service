package io.wisoft.prepair.interview.video.entity;

import io.wisoft.prepair.interview.video.entity.enums.VideoSessionStatus;
import io.wisoft.prepair.interview.common.support.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@Table(
        name = "video_session",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_video_session_member_date_seq",
                columnNames = {"member_id", "assigned_date", "daily_seq"}
        ),
        check = @CheckConstraint(
                name = "ck_video_session_daily_seq",
                constraint = "daily_seq BETWEEN 1 AND 3"
        )
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VideoSession extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "member_id", nullable = false)
    private UUID memberId;

    @Column(name = "set_no", nullable = false)
    private Integer setNo;

    @Column(name = "daily_seq", nullable = false)
    private Integer dailySeq;

    @Column(name = "assigned_date", nullable = false)
    private LocalDate assignedDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VideoSessionStatus status = VideoSessionStatus.IN_PROGRESS;

    public VideoSession(UUID memberId, int setNo, int dailySeq, LocalDate assignedDate) {
        this.memberId = memberId;
        this.setNo = setNo;
        this.dailySeq = dailySeq;
        this.assignedDate = assignedDate;
    }
}
