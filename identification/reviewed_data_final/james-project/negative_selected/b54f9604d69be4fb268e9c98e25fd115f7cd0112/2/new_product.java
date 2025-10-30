    public BulkResponse updateMessages(List<UpdatedRepresentation> updatedDocumentParts) {
        Preconditions.checkNotNull(updatedDocumentParts);
        BulkRequestBuilder bulkRequestBuilder = client.prepareBulk();
        updatedDocumentParts.forEach(updatedDocumentPart -> bulkRequestBuilder.add(
            client.prepareUpdate(
                indexName.getValue(),
                typeName.getValue(),
                updatedDocumentPart.getId())
            .setDoc(updatedDocumentPart.getUpdatedDocumentPart())));
        return bulkRequestBuilder.get();
    }