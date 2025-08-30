        public void chunkShouldReturnOneEmptyArrayWhenInputEmpty() {
            Flux<ByteBuffer> chunks = testee.chunkStream(new ByteArrayInputStream(new byte[0]), CHUNK_SIZE);
            assertThat(chunks.map(DataChunkerTest::read).toStream()).containsExactly(new byte[0]);
        }