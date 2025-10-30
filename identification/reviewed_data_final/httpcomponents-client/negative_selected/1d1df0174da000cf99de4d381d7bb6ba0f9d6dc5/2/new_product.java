    protected boolean isResponseTooLarge() throws IOException {
        if (!responseIsConsumed)
            isTooLarge = consumeResponse();

        return isTooLarge;
    }