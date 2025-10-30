    public void shouldCloseStandbyTasksOnShutdown() {
        standby.shutdown(false);
        expectLastCall();
        replay();

        taskManager.shutdown(false);
        verify(standby);
    }