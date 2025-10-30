    public void shouldInitializeNewActiveTasks() {
        EasyMock.expect(active.initializeNewTasks()).andReturn(new HashSet<TopicPartition>());
        EasyMock.expect(active.updateRestored(EasyMock.<Collection<TopicPartition>>anyObject())).
                andReturn(Collections.<TopicPartition>emptySet());
        EasyMock.expectLastCall();
        replay();
        taskManager.updateNewAndRestoringTasks();
        verify(active);
    }