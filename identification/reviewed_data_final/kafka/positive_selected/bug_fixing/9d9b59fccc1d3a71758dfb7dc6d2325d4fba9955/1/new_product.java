    int process(final int maxNumRecords, final long now) {
        int totalProcessed = 0;

        for (final Task task : activeTaskIterable()) {
            try {
                int processed = 0;
                while (processed < maxNumRecords && task.process(now)) {
                    processed++;
                }
                totalProcessed += processed;
            } catch (final TaskMigratedException e) {
                log.info("Failed to process stream task {} since it got migrated to another thread already. " +
                             "Will trigger a new rebalance and close all tasks as zombies together.", task.id());
                throw e;
            } catch (final RuntimeException e) {
                log.error("Failed to process stream task {} due to the following error:", task.id(), e);
                throw e;
            }
        }

        return totalProcessed;
    }