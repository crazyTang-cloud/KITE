        public void onPartitionsRevoked(final Collection<TopicPartition> assignment) {
            log.info("{} at state {}: partitions {} revoked at the beginning of consumer rebalance.\n" +
                    "\tcurrent assigned active tasks: {}\n" +
                    "\tcurrent assigned standby tasks: {}\n",
                logPrefix,
                state,
                assignment,
                activeTasks.keySet(), standbyTasks.keySet());

            final long start = time.milliseconds();
            try {
                setStateWhenNotInPendingShutdown(State.PARTITIONS_REVOKED);
                lastCleanMs = Long.MAX_VALUE; // stop the cleaning cycle until partitions are assigned
                // suspend active tasks
                suspendTasksAndState();
            } catch (final Throwable t) {
                rebalanceException = t;
                throw t;
            } finally {
                streamsMetadataState.onChange(Collections.<HostInfo, Set<TopicPartition>>emptyMap(), partitionAssignor.clusterMetadata());
                removeStreamTasks();
                removeStandbyTasks();

                log.info("{} partition revocation took {} ms.\n" +
                        "\tsuspended active tasks: {}\n" +
                        "\tsuspended standby tasks: {}\n" +
                        "\tprevious active tasks: {}\n",
                    logPrefix,
                    time.milliseconds() - start,
                    suspendedTasks.keySet(),
                    suspendedStandbyTasks.keySet(),
                    prevActiveTasks);
            }
        }