    public void shouldReturnTrueIfTaskIsCaughtUpOnClient() {
        client1 = EasyMock.createNiceMock(ClientState.class);
        expect(client1.lagFor(TASK_0_0)).andReturn(0L);
        allTasks =  mkSet(TASK_0_0);
        statefulTasks =  mkSet(TASK_0_0);
        clientStates = singletonMap(UUID_1, client1);
        replay(client1);
        createTaskAssignor();

        assertTrue(taskAssignor.taskIsCaughtUpOnClient(TASK_0_0, UUID_1));
    }