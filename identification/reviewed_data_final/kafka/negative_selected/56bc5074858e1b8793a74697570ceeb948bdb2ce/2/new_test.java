    public void shouldClosedUnInitializedTasksOnSuspend() {
        EasyMock.expect(t1.changelogPartitions()).andAnswer(Collections::emptyList);

        t1.close(false, false);
        EasyMock.expectLastCall();
        EasyMock.replay(t1);

        assignedTasks.addNewTask(t1);
        assertThat(assignedTasks.suspendOrCloseTasks(assignedTasks.allAssignedTaskIds(), revokedChangelogs), nullValue());

        EasyMock.verify(t1);
    }