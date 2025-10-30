    public BulkResponse updateMessages(List<UpdatedRepresentation> updatedDocumentParts) {
        Preconditions.checkNotNull(updatedDocumentParts);
        BulkRequestBuilder bulkRequestBuilder = client.prepareBulk();
        updatedDocumentParts.forEach(updatedDocumentPart -> bulkRequestBuilder.add(client.prepareUpdate(MAILBOX_INDEX, MESSAGE_TYPE, updatedDocumentPart.getId())
            .setDoc(updatedDocumentPart.getUpdatedDocumentPart())));
        return bulkRequestBuilder.get();
    }