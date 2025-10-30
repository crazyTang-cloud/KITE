    public void shouldAddActiveTasksToBothAssignedAndActive() throws Exception {
        client.assign(1, true);
        assertThat(client.activeTasks(), equalTo(Collections.singleton(1)));
        assertThat(client.assignedTasks(), equalTo(Collections.singleton(1)));
        assertThat(client.assignedTaskCount(), equalTo(1));
        assertThat(client.standbyTasks().size(), equalTo(0));
    }