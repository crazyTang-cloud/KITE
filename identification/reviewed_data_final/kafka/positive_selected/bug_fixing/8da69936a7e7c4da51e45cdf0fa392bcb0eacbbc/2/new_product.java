    public void addPreviousStandbyTasks(final String consumer, final Set<TaskId> standbyTasks) {
        prevStandbyTasks.addAll(standbyTasks);
        prevAssignedTasks.addAll(standbyTasks);
        prevStandbyTasksByConsumer.put(consumer, standbyTasks);
    }