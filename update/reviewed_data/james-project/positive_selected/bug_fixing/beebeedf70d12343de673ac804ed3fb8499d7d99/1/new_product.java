    public Flux<ByteBuffer> chunk(byte[] data, int chunkSize) {
        Preconditions.checkNotNull(data);
        Preconditions.checkArgument(chunkSize > 0, CHUNK_SIZE_MUST_BE_STRICTLY_POSITIVE);

        int size = data.length;
        int fullChunkCount = size / chunkSize;

        return Flux.concat(
            Flux.range(0, fullChunkCount)
                .map(i -> ByteBuffer.wrap(data, i * chunkSize, chunkSize)),
            lastChunk(data, chunkSize * fullChunkCount, fullChunkCount));
    }