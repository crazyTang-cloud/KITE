    static List<TaskMovement> getMovements(final Map<UUID, List<TaskId>> statefulActiveTaskAssignment,
        final Map<UUID, List<TaskId>> balancedStatefulActiveTaskAssignment,
        final int maxWarmupReplicas) {
        if (statefulActiveTaskAssignment.size() != balancedStatefulActiveTaskAssignment.size()) {
            throw new IllegalStateException("Tried to compute movements but assignments differ in size.");
        }

        final Map<TaskId, UUID> taskToDestinationClient = new HashMap<>();
        for (final Map.Entry<UUID, List<TaskId>> clientEntry : balancedStatefulActiveTaskAssignment.entrySet()) {
            final UUID destination = clientEntry.getKey();
            for (final TaskId task : clientEntry.getValue()) {
                taskToDestinationClient.put(task, destination);
            }
        }

        final List<TaskMovement> movements = new LinkedList<>();
        for (final Map.Entry<UUID, List<TaskId>> sourceClientEntry : statefulActiveTaskAssignment.entrySet()) {
            final UUID source = sourceClientEntry.getKey();

            for (final TaskId task : sourceClientEntry.getValue()) {
                final UUID destination = taskToDestinationClient.get(task);
                if (destination == null) {
                    log.error("Task {} is assigned to client {} in initial assignment but has no owner in the final " +
                                  "balanced assignment.", task, source);
                    throw new IllegalStateException("Found task in initial assignment that was not assigned in the final.");
                } else if (!source.equals(destination)) {
                    movements.add(new TaskMovement(task, source, destination));
                    if (movements.size() == maxWarmupReplicas) {
                        return movements;
                    }
                }
            }
        }
        return movements;
    }