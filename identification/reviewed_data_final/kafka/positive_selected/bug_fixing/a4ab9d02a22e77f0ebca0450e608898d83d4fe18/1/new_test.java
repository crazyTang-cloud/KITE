    public void testAssignWithoutStandby() {
        HashMap<Integer, ClientState<Integer>> statesWithNoPrevTasks = new HashMap<>();
        for (int i = 0; i < 6; i++) {
            statesWithNoPrevTasks.put(i, new ClientState<Integer>(1d));
        }
        Set<Integer> tasks;
        int numActiveTasks;
        int numAssignedTasks;

        Map<Integer, ClientState<Integer>> states;

        // # of clients and # of tasks are equal.
        states = copyStates(statesWithNoPrevTasks);
        tasks = mkSet(0, 1, 2, 3, 4, 5);
        TaskAssignor.assign(states, tasks, 0);
        numActiveTasks = 0;
        numAssignedTasks = 0;
        for (ClientState<Integer> assignment : states.values()) {
            numActiveTasks += assignment.activeTasks.size();
            numAssignedTasks += assignment.assignedTasks.size();
            assertEquals(1, assignment.activeTasks.size());
            assertEquals(1, assignment.assignedTasks.size());
        }
        assertEquals(tasks.size(), numActiveTasks);
        assertEquals(tasks.size(), numAssignedTasks);

        // # of clients < # of tasks
        tasks = mkSet(0, 1, 2, 3, 4, 5, 6, 7);
        states = copyStates(statesWithNoPrevTasks);
        TaskAssignor.assign(states, tasks, 0);
        numActiveTasks = 0;
        numAssignedTasks = 0;
        for (ClientState<Integer> assignment : states.values()) {
            numActiveTasks += assignment.activeTasks.size();
            numAssignedTasks += assignment.assignedTasks.size();
            assertTrue(1 <= assignment.activeTasks.size());
            assertTrue(2 >= assignment.activeTasks.size());
            assertTrue(1 <= assignment.assignedTasks.size());
            assertTrue(2 >= assignment.assignedTasks.size());
        }
        assertEquals(tasks.size(), numActiveTasks);
        assertEquals(tasks.size(), numAssignedTasks);

        // # of clients > # of tasks
        tasks = mkSet(0, 1, 2, 3);
        states = copyStates(statesWithNoPrevTasks);
        TaskAssignor.assign(states, tasks, 0);
        numActiveTasks = 0;
        numAssignedTasks = 0;
        for (ClientState<Integer> assignment : states.values()) {
            numActiveTasks += assignment.activeTasks.size();
            numAssignedTasks += assignment.assignedTasks.size();
            assertTrue(0 <= assignment.activeTasks.size());
            assertTrue(1 >= assignment.activeTasks.size());
            assertTrue(0 <= assignment.assignedTasks.size());
            assertTrue(1 >= assignment.assignedTasks.size());
        }
        assertEquals(tasks.size(), numActiveTasks);
        assertEquals(tasks.size(), numAssignedTasks);
    }