    public IndexResponse index(String id, String content) throws IOException {
        checkArgument(content);
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Indexing {}: {}", id, StringUtils.left(content, DEBUG_MAX_LENGTH_CONTENT));
        }
        return client.index(
            new IndexRequest(aliasName.getValue(), typeName.getValue(), id)
                .source(content, XContentType.JSON),
            RequestOptions.DEFAULT);
    }