    public BulkResponse deleteMessages(List<String> ids) {
        BulkRequestBuilder bulkRequestBuilder = client.prepareBulk();
        ids.forEach(id -> bulkRequestBuilder.add(client.prepareDelete(MAILBOX_INDEX, MESSAGE_TYPE, id)));
        return bulkRequestBuilder.get();
    }