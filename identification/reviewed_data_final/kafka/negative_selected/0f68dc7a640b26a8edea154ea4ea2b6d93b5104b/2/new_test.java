    public void shouldRefuseToUnassignActiveTaskAsStandby() {
        final ClientState clientState = new ClientState(1);
        clientState.assignActive(TASK_0_0);
        assertThrows(IllegalArgumentException.class, () -> clientState.unassignStandby(TASK_0_0));
    }