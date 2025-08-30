    private void shouldForwardRecordsIfWrappedStateStoreDoesNotCache(final boolean sendOldValues) {
        final WrappedStateStore<StateStore, String, String> store = mock(WrappedStateStore.class);
        final ProcessorContext context = mock(ProcessorContext.class);

        expect(store.setFlushListener(null, sendOldValues)).andReturn(false);
        if (sendOldValues) {
            context.forward("key1", new Change<>("newValue1",  "oldValue1"));
            context.forward("key2", new Change<>("newValue2",  "oldValue2"), To.all().withTimestamp(42L));
        } else {
            context.forward("key1", new Change<>("newValue1", null));
            context.forward("key2", new Change<>("newValue2", null), To.all().withTimestamp(42L));
        }
        expectLastCall();
        replay(store, context);

        final TimestampedTupleForwarder<String, String> forwarder =
            new TimestampedTupleForwarder<>(store, context, null, sendOldValues);
        forwarder.maybeForward("key1", "newValue1", "oldValue1");
        forwarder.maybeForward("key2", "newValue2", "oldValue2", 42L);

        verify(store, context);
    }