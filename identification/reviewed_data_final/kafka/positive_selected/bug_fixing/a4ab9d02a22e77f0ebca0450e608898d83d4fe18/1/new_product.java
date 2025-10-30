    public static <C, T extends Comparable<T>> void assign(Map<C, ClientState<T>> states, Set<T> tasks, int numStandbyReplicas) {
        long seed = 0L;
        for (C client : states.keySet()) {
            seed += client.hashCode();
        }

        TaskAssignor<C, T> assignor = new TaskAssignor<>(states, tasks, seed);

        // assign active tasks
        assignor.assignTasks();

        // assign standby tasks
        if (numStandbyReplicas > 0)
            assignor.assignStandbyTasks(numStandbyReplicas);
    }