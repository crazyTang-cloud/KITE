    void readPartShouldReturnEmptyWhenNone() {
        Optional<byte[]> maybeBytes = testee.readPart(BLOB_ID, POSITION).blockOptional();

        assertThat(maybeBytes).isEmpty();
    }