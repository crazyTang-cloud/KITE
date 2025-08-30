    public void resetProducer(final Producer<byte[], byte[]> producer) {
        if (processingMode != EXACTLY_ONCE_BETA) {
            throw new IllegalStateException(formatException("Exactly-once beta is not enabled"));
        }

        this.producer = Objects.requireNonNull(producer, "producer cannot be null");
        transactionInitialized = false;
    }