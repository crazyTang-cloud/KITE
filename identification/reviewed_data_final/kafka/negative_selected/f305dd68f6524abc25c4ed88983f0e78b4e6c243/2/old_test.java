    public void shouldThrowExceptionIfAnyExceptionsRaisedDuringCloseButStillCloseAllProcessorNodesTopology() {
        task.close(true, false);
        task = createTaskThatThrowsExceptionOnClose();
        task.initialize();
        try {
            task.close(true, false);
            fail("should have thrown runtime exception");
        } catch (final RuntimeException e) {
            task = null;
        }
        assertTrue(processorStreamTime.closed);
        assertTrue(source1.closed);
        assertTrue(source2.closed);
    }