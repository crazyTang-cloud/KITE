    public void shouldGetMovementsFromStateConstrainedToBalancedAssignment() {
        final int maxWarmupReplicas = Integer.MAX_VALUE;
        final Set<TaskId> allTasks = mkSet(TASK_0_0, TASK_0_1, TASK_0_2, TASK_1_0, TASK_1_1, TASK_1_2);

        final Map<UUID, List<TaskId>> stateConstrainedAssignment = mkMap(
            mkEntry(UUID_1, mkTaskList(TASK_0_0, TASK_1_2)),
            mkEntry(UUID_2, mkTaskList(TASK_0_1, TASK_1_0)),
            mkEntry(UUID_3, mkTaskList(TASK_0_2, TASK_1_1))
        );
        final Map<UUID, List<TaskId>> balancedAssignment = mkMap(
            mkEntry(UUID_1, mkTaskList(TASK_0_0, TASK_1_0)),
            mkEntry(UUID_2, mkTaskList(TASK_0_1, TASK_1_1)),
            mkEntry(UUID_3, mkTaskList(TASK_0_2, TASK_1_2))
        );
        final Map<TaskId, SortedSet<UUID>> tasksToCaughtUpClients = getMapWithNoCaughtUpClients(
            mkSet(TASK_0_0, TASK_0_1, TASK_0_2, TASK_1_0, TASK_1_1, TASK_1_2)
        );

        expectNoPreviousStandbys(client1, client2, client3);

        final Queue<TaskMovement> expectedMovements = new LinkedList<>();
        expectedMovements.add(new TaskMovement(TASK_1_2, UUID_1, UUID_3));
        expectedMovements.add(new TaskMovement(TASK_1_0, UUID_2, UUID_1));
        expectedMovements.add(new TaskMovement(TASK_1_1, UUID_3, UUID_2));

        assertThat(
            getMovements(
                stateConstrainedAssignment,
                balancedAssignment,
                tasksToCaughtUpClients,
                getClientStatesWithThreeClients(),
                getMapWithNumStandbys(allTasks, 1),
                maxWarmupReplicas),
            equalTo(expectedMovements));
    }