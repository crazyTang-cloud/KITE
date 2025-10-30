    public Mono<Void> deleteAttachment(AttachmentId attachmentId) {
        return cassandraAsyncExecutor.executeVoidReactor(
            deleteStatement
                .bind()
                .setString(ID, attachmentId.getId()));
    }