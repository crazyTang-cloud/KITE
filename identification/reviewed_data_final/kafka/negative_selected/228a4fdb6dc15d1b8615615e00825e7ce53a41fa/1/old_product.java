    void setState(final State newState) {
        synchronized (stateLock) {
            final State oldState = state;

            // there are cases when we shouldn't check if a transition is valid, e.g.,
            // when, for testing, a thread is closed multiple times. We could either
            // check here and immediately return for those cases, or add them to the transition
            // diagram (but then the diagram would be confusing and have transitions like
            // PENDING_SHUTDOWN->PENDING_SHUTDOWN).
            if (newState != State.DEAD && (state == State.PENDING_SHUTDOWN || state == State.DEAD)) {
                return;
            }

            if (!state.isValidTransition(newState)) {
                log.warn("{} Unexpected state transition from {} to {}.", logPrefix, oldState, newState);
                throw new StreamsException(logPrefix + " Unexpected state transition from " + oldState + " to " + newState);
            } else {
                log.info("{} State transition from {} to {}.", logPrefix, oldState, newState);
            }

            state = newState;
            if (stateListener != null) {
                stateListener.onChange(this, state, oldState);
            }
        }
    }