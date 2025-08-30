    public void shouldThrowIllegalArgumentExceptionIfAttemptingToRegisterStoreTwice() {
        stateManager.initialize(context);
        initializeConsumer(2, 1, t1);
        stateManager.register(store1, false, new TheStateRestoreCallback());
        try {
            stateManager.register(store1, false, new TheStateRestoreCallback());
            fail("should have raised an illegal argument exception as store has already been registered");
        } catch (final IllegalArgumentException e) {
            // pass
        }
    }