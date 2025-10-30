    public Optional<BulkResponse> delete(List<String> ids) throws IOException {
        try {
            BulkRequest request = new BulkRequest();
            ids.forEach(id -> request.add(
                new DeleteRequest(aliasName.getValue())
                    .type(NodeMappingFactory.DEFAULT_MAPPING_NAME)
                    .id(id)));
            return Optional.of(client.bulk(request, RequestOptions.DEFAULT));
        } catch (ValidationException e) {
            LOGGER.warn("Error while deleting index", e);
            return Optional.empty();
        }
    }