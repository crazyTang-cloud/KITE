    public void setUncaughtExceptionHandler(final Thread.UncaughtExceptionHandler eh) {
        if (state == State.CREATED) {
            for (final StreamThread thread : threads) {
                thread.setUncaughtExceptionHandler(eh);
            }

            if (globalStreamThread != null) {
                globalStreamThread.setUncaughtExceptionHandler(eh);
            }
        } else {
            throw new IllegalStateException("Can only set UncaughtExceptionHandler in CREATED state. " +
                    "Current state is: " + state);
        }
    }