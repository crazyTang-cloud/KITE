    public void addPreviousActiveTasks(final String consumer, final Set<TaskId> prevTasks) {
        prevActiveTasks.addAll(prevTasks);
        prevAssignedTasks.addAll(prevTasks);
        prevActiveTasksByConsumer.put(consumer, prevTasks);
    }