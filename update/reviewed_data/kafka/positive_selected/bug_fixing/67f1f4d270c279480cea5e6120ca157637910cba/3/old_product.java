    public synchronized FutureTransactionalResult beginCommittingTransaction() {
        ensureTransactional();
        maybeFailWithError();
        transitionTo(State.COMMITTING_TRANSACTION);
        return beginCompletingTransaction(true);
    }