package io.wisoft.prepair.interview.external.storage;

import java.io.InputStream;

public record MediaStream(
        InputStream content,
        long size,
        String type
) {
}
