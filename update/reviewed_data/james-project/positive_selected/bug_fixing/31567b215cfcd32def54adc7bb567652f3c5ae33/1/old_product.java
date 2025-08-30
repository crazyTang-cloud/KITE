    public CompletableFuture<Stream<Pair<MessageWithoutAttachment, Stream<MessageAttachmentRepresentation>>>> retrieveMessages(List<ComposedMessageIdWithMetaData> messageIds, FetchType fetchType, Optional<Integer> limit) {
        return CompletableFutureUtil.chainAll(
            getLimitedIdStream(messageIds.stream().distinct(), limit)
                .collect(JamesCollectors.chunker(cassandraConfiguration.getMessageReadChunkSize())),
            ids -> FluentFutureStream.of(
                ids.stream()
                    .map(id -> retrieveRow(id, fetchType)
                        .thenApply((ResultSet resultSet) ->
                            message(resultSet.one(), id, fetchType))))
                .completableFuture())
            .thenApply(stream -> stream.flatMap(Function.identity()));
    }