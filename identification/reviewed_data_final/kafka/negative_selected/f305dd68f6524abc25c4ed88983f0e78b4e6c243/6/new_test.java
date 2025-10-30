    public void shouldNotViolateAtLeastOnceWhenExceptionOccursDuringFlushStateWhenCommitting() {
        final MockProducer producer = new MockProducer();
        final Consumer<byte[], byte[]> consumer = EasyMock.createStrictMock(Consumer.class);
        EasyMock.expect(consumer.committed(EasyMock.anyObject(TopicPartition.class)))
                .andStubReturn(new OffsetAndMetadata(1L));
        EasyMock.replay(consumer);
        final StreamTask task = new StreamTask(taskId00, applicationId, partitions, topology, consumer,
                              changelogReader, eosConfig, streamsMetrics, stateDirectory, null, time, producer) {

            @Override
            protected void flushState() {
                throw new RuntimeException("KABOOM!");
            }
        };

        try {
            task.commit();
            fail("should have thrown an exception");
        } catch (Exception e) {
            // all good
        }
        EasyMock.verify(consumer);
    }