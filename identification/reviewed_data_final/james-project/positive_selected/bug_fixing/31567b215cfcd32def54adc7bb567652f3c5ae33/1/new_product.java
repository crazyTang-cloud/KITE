    public CompletableFuture<Stream<Pair<MessageWithoutAttachment, Stream<MessageAttachmentRepresentation>>>> retrieveMessages(
        List<ComposedMessageIdWithMetaData> messageIds,
        FetchType fetchType,
        Limit limit
    ) {
        return CompletableFutureUtil.chainAll(
            limit.applyOnStream(messageIds.stream().distinct())
                .collect(JamesCollectors.chunker(cassandraConfiguration.getMessageReadChunkSize())),
            ids -> FluentFutureStream.of(
                ids.stream()
                    .map(id -> retrieveRow(id, fetchType)
                        .thenApply((ResultSet resultSet) ->
                            message(resultSet.one(), id, fetchType))))
                .completableFuture())
            .thenApply(stream -> stream.flatMap(Function.identity()));
    }