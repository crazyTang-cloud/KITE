    protected byte[] getResponseBytes() {
        if (!outputStreamConsumed)
            consumeOutputStream();

        return sizeLimitedContent;
    }