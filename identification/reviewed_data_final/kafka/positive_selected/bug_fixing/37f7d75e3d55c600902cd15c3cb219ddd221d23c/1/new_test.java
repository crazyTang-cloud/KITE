    public void testRegisterPersistentStore() throws IOException {
        File baseDir = Files.createTempDirectory("test").toFile();
        try {
            long lastCheckpointedOffset = 10L;
            OffsetCheckpoint checkpoint = new OffsetCheckpoint(new File(baseDir, ProcessorStateManager.CHECKPOINT_FILE_NAME));
            checkpoint.write(Collections.singletonMap(new TopicPartition("persistentStore", 2), lastCheckpointedOffset));

            MockRestoreConsumer restoreConsumer = new MockRestoreConsumer();
            restoreConsumer.updatePartitions("persistentStore", Arrays.asList(
                    new PartitionInfo("persistentStore", 1, Node.noNode(), new Node[0], new Node[0]),
                    new PartitionInfo("persistentStore", 2, Node.noNode(), new Node[0], new Node[0])
            ));
            restoreConsumer.updateEndOffsets(Collections.singletonMap(new TopicPartition("persistentStore", 2), 13L));

            MockStateStore persistentStore = new MockStateStore("persistentStore", false); // non persistent store

            ProcessorStateManager stateMgr = new ProcessorStateManager(2, baseDir, restoreConsumer);
            try {
                restoreConsumer.reset();

                ArrayList<Integer> expectedKeys = new ArrayList<>();
                for (int i = 1; i <= 3; i++) {
                    long offset = (long) i;
                    int key = i * 10;
                    expectedKeys.add(key);
                    restoreConsumer.bufferRecord(
                            new ConsumerRecord<>("persistentStore", 2, offset, key, 0)
                    );
                }

                stateMgr.register(persistentStore, persistentStore.stateRestoreCallback);

                assertEquals(new TopicPartition("persistentStore", 2), restoreConsumer.assignedPartition);
                assertEquals(lastCheckpointedOffset, restoreConsumer.seekOffset);
                assertFalse(restoreConsumer.seekToBeginingCalled);
                assertTrue(restoreConsumer.seekToEndCalled);
                assertEquals(expectedKeys, persistentStore.keys);

            } finally {
                stateMgr.close(Collections.<TopicPartition, Long>emptyMap());
            }

        } finally {
            Utils.delete(baseDir);
        }
    }