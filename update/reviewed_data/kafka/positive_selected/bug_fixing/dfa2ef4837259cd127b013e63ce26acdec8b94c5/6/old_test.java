    public void shouldAddPreviousStandbyTasksToPreviousAssigned() throws Exception {
        client.addPreviousStandbyTasks(Utils.mkSet(1, 2));
        assertThat(client.previousActiveTasks().size(), equalTo(0));
        assertThat(client.previousAssignedTasks(), equalTo(Utils.mkSet(1, 2)));
    }