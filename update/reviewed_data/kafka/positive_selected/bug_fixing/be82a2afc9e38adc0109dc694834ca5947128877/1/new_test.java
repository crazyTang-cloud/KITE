    public void partitionReset() {
        state.subscribe(tp0);
        state.seek(tp0, 5);
        assertEquals(5L, (long) state.fetched(tp0));
        assertEquals(5L, (long) state.consumed(tp0));
        state.needOffsetReset(tp0);
        assertFalse(state.isFetchable(tp0));
        assertTrue(state.isOffsetResetNeeded(tp0));
        assertEquals(null, state.fetched(tp0));
        assertEquals(null, state.consumed(tp0));

        // seek should clear the reset and make the partition fetchable
        state.seek(tp0, 0);
        assertTrue(state.isFetchable(tp0));
        assertFalse(state.isOffsetResetNeeded(tp0));
    }