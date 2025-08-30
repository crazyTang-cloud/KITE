    public void shouldHaveAssignedTaskIfActiveTaskAssigned() throws Exception {
        client.assign(2, true);
        assertTrue(client.hasAssignedTask(2));
    }