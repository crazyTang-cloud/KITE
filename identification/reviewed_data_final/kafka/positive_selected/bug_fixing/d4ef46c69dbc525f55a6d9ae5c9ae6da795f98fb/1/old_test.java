    public void shouldNotCommitOnCloseRestoring() {
        stateManager.flush();
        EasyMock.expectLastCall();
        stateManager.checkpoint(EasyMock.eq(Collections.emptyMap()));
        EasyMock.expectLastCall();
        EasyMock.expect(stateManager.changelogPartitions()).andReturn(Collections.emptySet()).anyTimes();
        EasyMock.replay(stateManager);

        task = createOptimizedStatefulTask(createConfig(false, "100"), consumer);

        task.initializeIfNeeded();
        final Map<TopicPartition, Long> checkpoint = task.prepareCloseClean();
        task.closeClean(checkpoint);

        assertEquals(Task.State.CLOSED, task.state());

        EasyMock.verify(stateManager);
    }