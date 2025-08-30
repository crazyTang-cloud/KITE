    public void shouldHaveAssignedTaskIfStandbyTaskAssigned() throws Exception {
        client.assign(2, false);
        assertTrue(client.hasAssignedTask(2));
    }