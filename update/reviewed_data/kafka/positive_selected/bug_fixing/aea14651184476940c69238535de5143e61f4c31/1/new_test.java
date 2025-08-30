    public void shouldConvertToBinaryAndBack() throws Exception {
        final Bytes serialized = SessionKeySerde.toBinary(windowedKey, serde.serializer(), "dummy");
        final Windowed<String> result = SessionKeySerde.from(serialized.get(), Serdes.String().deserializer(), "dummy");
        assertEquals(windowedKey, result);
    }