    public void assignActive(final TaskId task) {
        assertNotAssigned(task);
        activeTasks.add(task);
    }