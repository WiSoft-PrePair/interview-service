package io.wisoft.prepair.interview.video.repository;

import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VideoAnswerRepository extends JpaRepository<VideoAnswer, UUID> {
}
