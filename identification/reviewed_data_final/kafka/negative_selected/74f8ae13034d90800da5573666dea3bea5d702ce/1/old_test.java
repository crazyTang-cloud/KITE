    public void shouldCloseActiveTasksOnShutdown() {
        active.close(true);
        expectLastCall();
        replay();

        taskManager.shutdown(true);
        verify(active);
    }