    public void previousStateConstructorShouldCreateAValidObject() {
        final ClientState clientState = new ClientState(
            mkSet(TASK_0_0, TASK_0_1),
            mkSet(TASK_0_2, TASK_0_3),
            mkMap(mkEntry(TASK_0_0, 5L), mkEntry(TASK_0_2, -1L)),
            4
        );

        // all the "next assignment" fields should be empty
        assertThat(clientState.activeTaskCount(), is(0));
        assertThat(clientState.activeTaskLoad(), is(0.0));
        assertThat(clientState.activeTasks(), is(empty()));
        assertThat(clientState.standbyTaskCount(), is(0));
        assertThat(clientState.standbyTasks(), is(empty()));
        assertThat(clientState.assignedTaskCount(), is(0));
        assertThat(clientState.assignedTasks(), is(empty()));

        // and the "previous assignment" fields should match the constructor args
        assertThat(clientState.prevActiveTasks(), is(mkSet(TASK_0_0, TASK_0_1)));
        assertThat(clientState.prevStandbyTasks(), is(mkSet(TASK_0_2, TASK_0_3)));
        assertThat(clientState.previousAssignedTasks(), is(mkSet(TASK_0_0, TASK_0_1, TASK_0_2, TASK_0_3)));
        assertThat(clientState.capacity(), is(4));
        assertThat(clientState.lagFor(TASK_0_0), is(5L));
        assertThat(clientState.lagFor(TASK_0_2), is(-1L));
    }