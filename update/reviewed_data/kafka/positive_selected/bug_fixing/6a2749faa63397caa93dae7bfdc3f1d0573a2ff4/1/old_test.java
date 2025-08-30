    private void shouldForwardRecordsIfWrappedStateStoreDoesNotCache(final boolean sendOldValues) {
        final WrappedStateStore<StateStore, String, String> store = mock(WrappedStateStore.class);
        final ProcessorContext context = mock(ProcessorContext.class);

        expect(store.setFlushListener(null, sendOldValues)).andReturn(false);
        if (sendOldValues) {
            context.forward("key", new Change<>("newValue",  "oldValue"));
        } else {
            context.forward("key", new Change<>("newValue", null));
        }
        expectLastCall();
        replay(store, context);

        new TimestampedTupleForwarder<>(store, context, null, sendOldValues)
            .maybeForward("key", "newValue", "oldValue");

        verify(store, context);
    }