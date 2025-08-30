    public void shouldAddPreviousActiveTasksToPreviousAssignedAndPreviousActive() throws Exception {
        client.addPreviousActiveTasks(Utils.mkSet(1, 2));
        assertThat(client.previousActiveTasks(), equalTo(Utils.mkSet(1, 2)));
        assertThat(client.previousAssignedTasks(), equalTo(Utils.mkSet(1, 2)));
    }