    public void testPollRedelivery() throws Exception {
        expectInitializeTask();

        // If a retriable exception is thrown, we should redeliver the same batch, pausing the consumer in the meantime
        expectConsumerPoll(1);
        expectConvertMessages(1);
        Capture<Collection<SinkRecord>> records = EasyMock.newCapture(CaptureType.ALL);
        sinkTask.put(EasyMock.capture(records));
        EasyMock.expectLastCall().andThrow(new RetriableException("retry"));
        // Pause
        EasyMock.expect(consumer.assignment()).andReturn(new HashSet<>(Arrays.asList(TOPIC_PARTITION, TOPIC_PARTITION2)));
        consumer.pause(TOPIC_PARTITION);
        PowerMock.expectLastCall();
        consumer.pause(TOPIC_PARTITION2);
        PowerMock.expectLastCall();

        // Retry delivery should succeed
        expectConsumerPoll(0);
        sinkTask.put(EasyMock.capture(records));
        EasyMock.expectLastCall();
        // And unpause
        EasyMock.expect(consumer.assignment()).andReturn(new HashSet<>(Arrays.asList(TOPIC_PARTITION, TOPIC_PARTITION2)));
        consumer.resume(TOPIC_PARTITION);
        PowerMock.expectLastCall();
        consumer.resume(TOPIC_PARTITION2);
        PowerMock.expectLastCall();

        PowerMock.replayAll();

        workerTask.start(TASK_PROPS);
        workerTask.joinConsumerGroupAndStart();
        workerTask.poll(Long.MAX_VALUE);
        workerTask.poll(Long.MAX_VALUE);

        PowerMock.verifyAll();
    }