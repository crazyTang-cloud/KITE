    void buildShouldWorkWhenTextualContentFromParserIsEmpty() {
        MimePart.builder()
            .addBodyContent(new ByteArrayInputStream(new byte[] {}))
            .addMediaType("text")
            .addSubType("plain")
            .build();
    }