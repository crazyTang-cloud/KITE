    public CompletableFuture<Void> deleteAttachment(AttachmentId attachmentId) {
        return cassandraAsyncExecutor.executeVoid(
            deleteStatement
                .bind()
                .setString(ID, attachmentId.getId()));
    }