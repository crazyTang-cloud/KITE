    public void shouldShutdownTaskManagerOnClose() throws InterruptedException {
        final Consumer<byte[], byte[]> consumer = EasyMock.createNiceMock(Consumer.class);
        final TaskManager taskManager = EasyMock.createNiceMock(TaskManager.class);
        taskManager.setConsumer(EasyMock.anyObject(Consumer.class));
        EasyMock.expectLastCall();
        taskManager.shutdown(true);
        EasyMock.expectLastCall();
        EasyMock.replay(taskManager, consumer);

        StreamThread.StreamsMetricsThreadImpl streamsMetrics = new StreamThread.StreamsMetricsThreadImpl(metrics, "", "", Collections.<String, String>emptyMap());
        final StreamThread thread = new StreamThread(internalTopologyBuilder,
                                                     clientId,
                                                     "",
                                                     config,
                                                     processId,
                                                     mockTime,
                                                     streamsMetadataState,
                                                     taskManager,
                                                     streamsMetrics,
                                                     clientSupplier,
                                                     consumer,
                                                     stateDirectory);
        thread.setState(StreamThread.State.RUNNING);
        thread.shutdown();
        thread.run();
        EasyMock.verify(taskManager);
    }