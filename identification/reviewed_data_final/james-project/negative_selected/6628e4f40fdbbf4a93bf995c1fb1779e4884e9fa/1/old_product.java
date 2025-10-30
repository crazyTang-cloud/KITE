    public IndexResponse indexMessage(String id, String content) {
        checkArgument(content);
        try (Client client = clientProvider.get()) {
            return client.prepareIndex(MAILBOX_INDEX, MESSAGE_TYPE, id)
                .setSource(content)
                .get();
        }
    }