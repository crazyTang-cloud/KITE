    public Optional<BulkResponse> delete(List<String> ids) throws IOException {
        try {
            BulkRequest request = new BulkRequest();
            ids.forEach(id -> request.add(
                new DeleteRequest(
                    aliasName.getValue(),
                    typeName.getValue(),
                    id)));
            return Optional.of(client.bulk(request, RequestOptions.DEFAULT));
        } catch (ValidationException e) {
            LOGGER.warn("Error while deleting index", e);
            return Optional.empty();
        }
    }