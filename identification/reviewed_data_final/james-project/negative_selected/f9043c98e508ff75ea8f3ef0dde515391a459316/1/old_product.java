    Mono<byte[]> readPart(BlobId blobId, int position) {
        return cassandraAsyncExecutor.executeSingleRow(
            selectPart.bind()
                .setString(ID, blobId.asString())
                .setInt(BlobParts.CHUNK_NUMBER, position))
            .map(this::rowToData);
    }