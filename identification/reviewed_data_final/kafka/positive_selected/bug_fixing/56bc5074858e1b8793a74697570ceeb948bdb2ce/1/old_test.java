    public void shouldCloseStandbyTasksOnShutdown() {
        standby.close(false);
        expectLastCall();
        replay();

        taskManager.shutdown(false);
        verify(standby);
    }