    public void shouldAbortTransactionOnDirtyClosedIfEosEnabled() throws Exception {
        final MockProducer producer = new MockProducer();
        task = new StreamTask(taskId00, applicationId, partitions, topology, consumer, changelogReader,
            eosConfig, streamsMetrics, stateDirectory, null, time, producer);

        task.close(false, false);
        task = null;
        assertTrue(producer.transactionAborted());
    }