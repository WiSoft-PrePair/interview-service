package io.wisoft.prepair.interview.external.gemini.support;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

public class FullReadInputStream extends FilterInputStream {

    public FullReadInputStream(InputStream in) {
        super(in);
    }

    @Override
    public int read(byte[] buffer, int offset, int length) throws IOException {
        int read = in.readNBytes(buffer, offset, length);

        return (read == 0 && length > 0) ? -1 : read;
    }
}
