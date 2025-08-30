    public void shouldHaveAssignedTaskIfStandbyTaskAssigned() throws Exception {
        final TaskId tid = new TaskId(0, 2);

        client.assign(tid, false);
        assertTrue(client.hasAssignedTask(tid));
    }