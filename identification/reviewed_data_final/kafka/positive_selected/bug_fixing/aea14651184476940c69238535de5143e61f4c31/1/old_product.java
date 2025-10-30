    public static <K> Bytes toBinary(final Windowed<K> sessionKey, final Serializer<K> serializer) {
        final byte[] bytes = serializer.serialize(SESSIONKEY, sessionKey.key());
        ByteBuffer buf = ByteBuffer.allocate(bytes.length + 2 * TIMESTAMP_SIZE);
        buf.put(bytes);
        buf.putLong(sessionKey.window().end());
        buf.putLong(sessionKey.window().start());
        return new Bytes(buf.array());
    }