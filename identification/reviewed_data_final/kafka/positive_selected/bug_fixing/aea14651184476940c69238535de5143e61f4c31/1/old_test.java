    public void shouldConvertToBinaryAndBack() throws Exception {
        final Bytes serialized = SessionKeySerde.toBinary(windowedKey, serde.serializer());
        final Windowed<String> result = SessionKeySerde.from(serialized.get(), Serdes.String().deserializer());
        assertEquals(windowedKey, result);
    }