        public void onPartitionsAssigned(final Collection<TopicPartition> assignment) {
            log.debug("{} at state {}: partitions {} assigned at the end of consumer rebalance.\n" +
                            "\tcurrent suspended active tasks: {}\n" +
                            "\tcurrent suspended standby tasks: {}\n",
                    logPrefix,
                    streamThread.state,
                    assignment,
                    taskManager.suspendedActiveTaskIds(),
                    taskManager.suspendedStandbyTaskIds());

            final long start = time.milliseconds();
            try {
                if (!streamThread.setState(State.PARTITIONS_ASSIGNED)) {
                    return;
                }
                taskManager.createTasks(assignment);
                final RuntimeException exception = streamThread.unAssignChangeLogPartitions();
                if (exception != null) {
                    throw exception;
                }
                streamThread.refreshMetadataState();
            } catch (final Throwable t) {
                streamThread.setRebalanceException(t);
                throw t;
            } finally {
                log.info("{} partition assignment took {} ms.\n" +
                                 "\tcurrent active tasks: {}\n" +
                                 "\tcurrent standby tasks: {}\n" +
                                 "\tprevious active tasks: {}\n",
                         logPrefix,
                         time.milliseconds() - start,
                         taskManager.activeTaskIds(),
                         taskManager.standbyTaskIds(),
                         taskManager.prevActiveTaskIds());
            }
        }