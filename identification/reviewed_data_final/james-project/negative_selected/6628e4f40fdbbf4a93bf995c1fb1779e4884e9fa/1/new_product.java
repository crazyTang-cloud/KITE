    public IndexResponse indexMessage(String id, String content) {
        checkArgument(content);
        return client.prepareIndex(MAILBOX_INDEX, MESSAGE_TYPE, id)
            .setSource(content)
            .get();
    }