    public static Windowed<Bytes> fromStoreBytesKey(final byte[] binaryKey,
                                               final long windowSize) {
        final Bytes key = Bytes.wrap(extractStoreKeyBytes(binaryKey));
        final Window window = extractStoreWindow(binaryKey, windowSize);
        return new Windowed<>(key, window);
    }