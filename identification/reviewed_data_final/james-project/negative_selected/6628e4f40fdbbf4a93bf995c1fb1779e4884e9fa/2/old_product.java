    public BulkResponse deleteMessages(List<String> ids) {
        try (Client client = clientProvider.get()) {
            BulkRequestBuilder bulkRequestBuilder = client.prepareBulk();
            ids.forEach(id -> bulkRequestBuilder.add(client.prepareDelete(MAILBOX_INDEX, MESSAGE_TYPE, id)));
            return bulkRequestBuilder.get();
        }
    }