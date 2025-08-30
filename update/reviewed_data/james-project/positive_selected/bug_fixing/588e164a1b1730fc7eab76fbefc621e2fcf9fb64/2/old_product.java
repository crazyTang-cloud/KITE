    public CompletableFuture<Void> storeAttachment(Attachment attachment) {
        return blobsDAO.save(attachment.getBytes())
            // BlobDAO supports saving null blobs. But attachments ensure there blobs are never null. Hence optional unboxing is safe here.
            .thenApply(Optional::get)
            .thenApply(blobId ->
                insertStatement.bind()
                    .setUUID(ID_AS_UUID, attachment.getAttachmentId().asUUID())
                    .setString(ID, attachment.getAttachmentId().getId())
                    .setLong(SIZE, attachment.getSize())
                    .setString(TYPE, attachment.getType())
                    .setString(BLOB_ID, blobId.getId()))
            .thenCompose(cassandraAsyncExecutor::executeVoid);
    }