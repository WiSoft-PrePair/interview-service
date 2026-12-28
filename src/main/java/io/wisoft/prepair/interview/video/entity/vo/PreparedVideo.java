package io.wisoft.prepair.interview.video.entity.vo;

import jakarta.persistence.Embeddable;

@Embeddable
public record PreparedVideo(
        String uri,
        String mimeType
) {
}
