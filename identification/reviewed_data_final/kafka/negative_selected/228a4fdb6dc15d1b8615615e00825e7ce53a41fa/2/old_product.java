        public void onPartitionsAssigned(final Collection<TopicPartition> assignment) {
            log.debug("{} at state {}: new partitions {} assigned at the end of consumer rebalance.\n" +
                    "\tassigned active tasks: {}\n" +
                    "\tassigned standby tasks: {}\n" +
                    "\tcurrent suspended active tasks: {}\n" +
                    "\tcurrent suspended standby tasks: {}\n" +
                    "\tprevious active tasks: {}",
                logPrefix,
                state,
                assignment,
                partitionAssignor.activeTasks().keySet(),
                partitionAssignor.standbyTasks().keySet(),
                suspendedTasks.keySet(),
                suspendedStandbyTasks.keySet(),
                prevActiveTasks);

            final long start = time.milliseconds();
            try {
                storeChangelogReader =
                    new StoreChangelogReader(getName(), restoreConsumer, time, requestTimeOut,
                                             globalStateRestoreListener);
                setState(State.ASSIGNING_PARTITIONS);
                // do this first as we may have suspended standby tasks that
                // will become active or vice versa
                closeNonAssignedSuspendedStandbyTasks();
                closeNonAssignedSuspendedTasks();
                addStreamTasks(assignment, start);
                storeChangelogReader.restore();
                addStandbyTasks(start);
                streamsMetadataState.onChange(partitionAssignor.getPartitionsByHostState(), partitionAssignor.clusterMetadata());
                lastCleanMs = time.milliseconds(); // start the cleaning cycle
                setState(State.RUNNING);
            } catch (final Throwable t) {
                rebalanceException = t;
                throw t;
            } finally {
                log.info("{} partition assignment took {} ms.\n" +
                        "\tcurrent active tasks: {}\n" +
                        "\tcurrent standby tasks: {}\n" +
                        "\tprevious active tasks: {}\n",
                    logPrefix,
                    time.milliseconds() - start,
                    activeTasks.keySet(),
                    standbyTasks.keySet(),
                    prevActiveTasks);
            }
        }