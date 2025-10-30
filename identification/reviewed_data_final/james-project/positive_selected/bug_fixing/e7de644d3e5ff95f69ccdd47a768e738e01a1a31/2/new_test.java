    void buildShouldWorkWhenTextualContentFromParserIsEmpty() {
        MimePart.builder()
            .addBodyContent(new ByteArrayInputStream(new byte[] {}))
            .addMediaType(MediaType.of("text"))
            .addSubType(SubType.of("plain"))
            .build();
    }