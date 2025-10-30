    void readPartShouldReturnPreviouslySavedData() {
        testee.writePart(ByteBuffer.wrap(DATA), BLOB_ID, POSITION).block();

        Optional<byte[]> maybeBytes = testee.readPart(BLOB_ID, POSITION).blockOptional();

        assertThat(maybeBytes).contains(DATA);
    }