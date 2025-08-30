    public CompletableFuture<Void> storeAttachment(DAOAttachmentModel attachment) {
        return cassandraAsyncExecutor.executeVoid(
            insertStatement.bind()
                .setUUID(ID_AS_UUID, attachment.getAttachmentId().asUUID())
                .setString(ID, attachment.getAttachmentId().getId())
                .setLong(SIZE, attachment.getSize())
                .setString(TYPE, attachment.getType())
                .setString(BLOB_ID, attachment.getBlobId().getId()));
    }