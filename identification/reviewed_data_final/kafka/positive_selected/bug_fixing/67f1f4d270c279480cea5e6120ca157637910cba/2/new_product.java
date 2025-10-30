    public synchronized TransactionalRequestResult beginAbortingTransaction() {
        ensureTransactional();
        if (isFenced())
            throw new ProducerFencedException("There is a newer producer using the same transactional.id.");
        transitionTo(State.ABORTING_TRANSACTION);
        return beginCompletingTransaction(false);
    }