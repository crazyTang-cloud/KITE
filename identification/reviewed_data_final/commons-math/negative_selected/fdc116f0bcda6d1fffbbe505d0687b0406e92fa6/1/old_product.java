    public void nextBytes(byte[] bytes,
                          int start,
                          int len) {
        if (start < 0 ||
            start >= bytes.length) {
            throw new OutOfRangeException(start, 0, bytes.length);
        }
        final int max = bytes.length - start;
        if (len <= 0 ||
            len > max) {
            throw new OutOfRangeException(len, 0, max);
        }

        nextBytesFill(bytes, start, len);
    }