    public IndexResponse indexMessage(String id, String content) {
        checkArgument(content);
        LOGGER.debug(String.format("Indexing %s: %s", id, content));
        return client.prepareIndex(indexName, typeName, id)
            .setSource(content)
            .get();
    }