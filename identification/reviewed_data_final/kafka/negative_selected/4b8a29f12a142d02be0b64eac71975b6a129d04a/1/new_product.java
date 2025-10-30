    boolean updateNewAndRestoringTasks() {
        final Set<TopicPartition> resumed = active.initializeNewTasks();
        standby.initializeNewTasks();

        final Collection<TopicPartition> restored = changelogReader.restore(active);
        resumed.addAll(active.updateRestored(restored));

        if (!resumed.isEmpty()) {
            log.trace("Resuming partitions {}", resumed);
            consumer.resume(resumed);
        }
        if (active.allTasksRunning()) {
            assignStandbyPartitions();
            return true;
        }
        return false;
    }