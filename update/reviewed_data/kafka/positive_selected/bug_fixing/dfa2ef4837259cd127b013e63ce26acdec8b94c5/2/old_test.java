    public void shouldAddStandbyTasksToBothStandbyAndActive() throws Exception {
        client.assign(1, false);
        assertThat(client.assignedTasks(), equalTo(Collections.singleton(1)));
        assertThat(client.standbyTasks(), equalTo(Collections.singleton(1)));
        assertThat(client.assignedTaskCount(), equalTo(1));
        assertThat(client.activeTasks().size(), equalTo(0));
    }