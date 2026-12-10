package io.wisoft.prepair.interview.external.storage;

public record MediaFile(
        byte[] bytes,
        String type
) {
}
