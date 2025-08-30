    static List<TaskMovement> getMovements(final Map<UUID, List<TaskId>> statefulActiveTaskAssignment,
                                           final Map<UUID, List<TaskId>> balancedStatefulActiveTaskAssignment,
                                           final Map<TaskId, SortedSet<UUID>> tasksToCaughtUpClients,
                                           final Map<UUID, ClientState> clientStates,
                                           final Map<TaskId, Integer> tasksToRemainingStandbys,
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

        int remainingAllowedWarmupReplicas = maxWarmupReplicas;
        final List<TaskMovement> movements = new LinkedList<>();
        for (final Map.Entry<UUID, List<TaskId>> sourceClientEntry : statefulActiveTaskAssignment.entrySet()) {
            final UUID source = sourceClientEntry.getKey();

            final Iterator<TaskId> sourceClientTasksIterator = sourceClientEntry.getValue().iterator();
            while (sourceClientTasksIterator.hasNext()) {
                final TaskId task = sourceClientTasksIterator.next();
                final UUID destination = taskToDestinationClient.get(task);
                if (destination == null) {
                    log.error("Task {} is assigned to client {} in initial assignment but has no owner in the final " +
                                  "balanced assignment.", task, source);
                    throw new IllegalStateException("Found task in initial assignment that was not assigned in the final.");
                } else if (!source.equals(destination)) {
                    if (destinationClientIsCaughtUp(task, destination, tasksToCaughtUpClients)) {
                        sourceClientTasksIterator.remove();
                        statefulActiveTaskAssignment.get(destination).add(task);
                    } else {
                        if (clientStates.get(destination).prevStandbyTasks().contains(task)
                                && tasksToRemainingStandbys.get(task) > 0
                        ) {
                            decrementRemainingStandbys(task, tasksToRemainingStandbys);
                        } else {
                            --remainingAllowedWarmupReplicas;
                        }

                        movements.add(new TaskMovement(task, source, destination));
                        if (remainingAllowedWarmupReplicas == 0) {
                            return movements;
                        }
                    }
                }
            }
        }
        return movements;
    }