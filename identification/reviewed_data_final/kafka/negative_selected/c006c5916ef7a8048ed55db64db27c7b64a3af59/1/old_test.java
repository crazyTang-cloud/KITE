    public void testCleanupTasksOnStop() throws Exception {
        offsetBackingStore.configure(EasyMock.anyObject(Map.class));
        EasyMock.expectLastCall();
        offsetBackingStore.start();
        EasyMock.expectLastCall();

        // Create
        TestSourceTask task = PowerMock.createMock(TestSourceTask.class);
        WorkerSourceTask workerTask = PowerMock.createMock(WorkerSourceTask.class);

        PowerMock.mockStatic(Worker.class);
        PowerMock.expectPrivate(Worker.class, "instantiateTask", new Object[]{TestSourceTask.class}).andReturn(task);

        PowerMock.expectNew(
                WorkerSourceTask.class, EasyMock.eq(TASK_ID), EasyMock.eq(task),
                EasyMock.anyObject(Converter.class),
                EasyMock.anyObject(Converter.class),
                EasyMock.anyObject(KafkaProducer.class),
                EasyMock.anyObject(OffsetStorageReader.class),
                EasyMock.anyObject(OffsetStorageWriter.class),
                EasyMock.anyObject(WorkerConfig.class),
                EasyMock.anyObject(Time.class))
                .andReturn(workerTask);
        Properties origProps = new Properties();
        origProps.put(TaskConfig.TASK_CLASS_CONFIG, TestSourceTask.class.getName());
        workerTask.start(origProps);
        EasyMock.expectLastCall();

        // Remove on Worker.stop()
        workerTask.stop();
        EasyMock.expectLastCall();
        EasyMock.expect(workerTask.awaitStop(EasyMock.anyLong())).andReturn(true);
        // Note that in this case we *do not* commit offsets since it's an unclean shutdown
        workerTask.close();
        EasyMock.expectLastCall();

        offsetBackingStore.stop();
        EasyMock.expectLastCall();

        PowerMock.replayAll();

        worker = new Worker(new MockTime(), config, offsetBackingStore);
        worker.start();
        worker.addTask(TASK_ID, new TaskConfig(Utils.propsToStringMap(origProps)));
        worker.stop();

        PowerMock.verifyAll();
    }