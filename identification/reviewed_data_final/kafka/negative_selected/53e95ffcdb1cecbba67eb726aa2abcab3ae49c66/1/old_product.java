    public synchronized TransactionalRequestResult initializeTransactions() {
        return handleCachedTransactionRequestResult(() -> {
            transitionTo(State.INITIALIZING);
            setProducerIdAndEpoch(ProducerIdAndEpoch.NONE);
            InitProducerIdRequest.Builder builder = new InitProducerIdRequest.Builder(transactionalId, transactionTimeoutMs);
            InitProducerIdHandler handler = new InitProducerIdHandler(builder);
            enqueueRequest(handler);
            return handler.result;
        }, State.INITIALIZING);
    }