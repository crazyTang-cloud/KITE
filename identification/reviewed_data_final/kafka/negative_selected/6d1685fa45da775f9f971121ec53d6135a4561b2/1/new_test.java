    public void shouldThrowFenceProducerIfTransactionsNotInitialized() {
        buildMockProducer(true);
        producer.fenceProducer();
    }