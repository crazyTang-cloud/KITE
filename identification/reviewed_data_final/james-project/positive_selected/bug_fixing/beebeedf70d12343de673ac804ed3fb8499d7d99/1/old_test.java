    public void chunkShouldReturnOneEmptyArrayWhenInputEmpty() {
        Stream<Pair<Integer, ByteBuffer>> chunks = testee.chunk(new byte[0], CHUNK_SIZE);
        ByteBuffer emptyBuffer = ByteBuffer.wrap(new byte[0]);
        assertThat(chunks)
            .containsOnlyElementsOf(ImmutableList.of(Pair.of(0, emptyBuffer)));
    }