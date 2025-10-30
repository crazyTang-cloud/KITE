    public Stream<Pair<Integer, ByteBuffer>> chunk(byte[] data, int chunkSize) {
        Preconditions.checkNotNull(data);
        Preconditions.checkArgument(chunkSize > 0, "ChunkSize can not be negative");

        int size = data.length;
        int fullChunkCount = size / chunkSize;

        return Stream.concat(
            IntStream.range(0, fullChunkCount)
                .mapToObj(i -> Pair.of(i, ByteBuffer.wrap(data, i * chunkSize, chunkSize))),
            lastChunk(data, chunkSize * fullChunkCount, fullChunkCount));
    }