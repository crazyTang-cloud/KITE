    public void shouldComputeTaskLags() {
        final Map<TaskId, Long> taskOffsetSums = mkMap(
            mkEntry(taskId01, 0L),
            mkEntry(taskId02, 100L)
        );
        final Map<TaskId, Long> allTaskEndOffsetSums = mkMap(
            mkEntry(taskId01, 500L),
            mkEntry(taskId02, 100L)
        );
        client.addPreviousTasksAndOffsetSums(taskOffsetSums);
        client.computeTaskLags(null, allTaskEndOffsetSums);

        assertThat(client.lagFor(taskId01), equalTo(500L));
        assertThat(client.lagFor(taskId02), equalTo(0L));
    }