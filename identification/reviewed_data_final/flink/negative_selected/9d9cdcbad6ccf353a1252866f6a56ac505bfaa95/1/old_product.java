	public final void initializeState(FunctionInitializationContext context) throws Exception {
		// when we are restoring state with pendingCommitTransactions, we don't really know whether the
		// transactions were already committed, or whether there was a failure between
		// completing the checkpoint on the master, and notifying the writer here.

		// (the common case is actually that is was already committed, the window
		// between the commit on the master and the notification here is very small)

		// it is possible to not have any transactions at all if there was a failure before
		// the first completed checkpoint, or in case of a scale-out event, where some of the
		// new task do not have and transactions assigned to check)

		// we can have more than one transaction to check in case of a scale-in event, or
		// for the reasons discussed in the 'notifyCheckpointComplete()' method.

		state = context.getOperatorStateStore().getListState(stateDescriptor);

		if (context.isRestored()) {
			LOG.info("{} - restoring state", name());

			for (State<TXN, CONTEXT> operatorState : state.get()) {
				userContext = operatorState.getContext();
				List<TXN> recoveredTransactions = operatorState.getPendingCommitTransactions();
				for (TXN recoveredTransaction : recoveredTransactions) {
					// If this fails, there is actually a data loss
					recoverAndCommit(recoveredTransaction);
					LOG.info("{} committed recovered transaction {}", name(), recoveredTransaction);
				}

				recoverAndAbort(operatorState.getPendingTransaction());
				LOG.info("{} aborted recovered transaction {}", name(), operatorState.getPendingTransaction());

				if (userContext.isPresent()) {
					finishRecoveringContext();
				}
			}
		}
		// if in restore we didn't get any userContext or we are initializing from scratch
		if (userContext == null) {
			LOG.info("{} - no state to restore {}", name());

			userContext = initializeUserContext();
		}
		this.pendingCommitTransactions.clear();

		currentTransaction = beginTransaction();
		LOG.debug("{} - started new transaction '{}'", name(), currentTransaction);
	}