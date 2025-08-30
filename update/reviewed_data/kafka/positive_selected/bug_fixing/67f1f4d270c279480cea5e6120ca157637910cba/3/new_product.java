    public synchronized TransactionalRequestResult beginCommittingTransaction() {
        ensureTransactional();
        maybeFailWithError();
        transitionTo(State.COMMITTING_TRANSACTION);
        return beginCompletingTransaction(true);
    }