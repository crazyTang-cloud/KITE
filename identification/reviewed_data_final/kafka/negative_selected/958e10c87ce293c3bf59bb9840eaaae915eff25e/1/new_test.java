    public void testChangeLogOffsets() throws IOException {
        File baseDir = Files.createTempDirectory(stateDir).toFile();
        try {
            long lastCheckpointedOffset = 10L;
            String storeName1 = "store1";
            String storeName2 = "store2";
            String storeName3 = "store3";

            String storeTopicName1 = ProcessorStateManager.storeChangelogTopic(applicationId, storeName1);
            String storeTopicName2 = ProcessorStateManager.storeChangelogTopic(applicationId, storeName2);
            String storeTopicName3 = ProcessorStateManager.storeChangelogTopic(applicationId, storeName3);

            OffsetCheckpoint checkpoint = new OffsetCheckpoint(new File(baseDir, ProcessorStateManager.CHECKPOINT_FILE_NAME));
            checkpoint.write(Collections.singletonMap(new TopicPartition(storeTopicName1, 0), lastCheckpointedOffset));

            MockRestoreConsumer restoreConsumer = new MockRestoreConsumer();

            restoreConsumer.updatePartitions(storeTopicName1, Utils.mkList(
                    new PartitionInfo(storeTopicName1, 0, Node.noNode(), new Node[0], new Node[0])
            ));
            restoreConsumer.updatePartitions(storeTopicName2, Utils.mkList(
                    new PartitionInfo(storeTopicName2, 0, Node.noNode(), new Node[0], new Node[0])
            ));
            restoreConsumer.updatePartitions(storeTopicName3, Utils.mkList(
                    new PartitionInfo(storeTopicName3, 0, Node.noNode(), new Node[0], new Node[0]),
                    new PartitionInfo(storeTopicName3, 1, Node.noNode(), new Node[0], new Node[0])
            ));

            TopicPartition partition1 = new TopicPartition(storeTopicName1, 0);
            TopicPartition partition2 = new TopicPartition(storeTopicName2, 0);
            TopicPartition partition3 = new TopicPartition(storeTopicName3, 1);

            Map<TopicPartition, Long> endOffsets = new HashMap<>();
            endOffsets.put(partition1, 13L);
            endOffsets.put(partition2, 17L);
            restoreConsumer.updateEndOffsets(endOffsets);

            MockStateStoreSupplier.MockStateStore store1 = new MockStateStoreSupplier.MockStateStore(storeName1, true);
            MockStateStoreSupplier.MockStateStore store2 = new MockStateStoreSupplier.MockStateStore(storeName2, true);
            MockStateStoreSupplier.MockStateStore store3 = new MockStateStoreSupplier.MockStateStore(storeName3, true);

            // if there is an source partition, inherit the partition id
            Set<TopicPartition> sourcePartitions = Utils.mkSet(new TopicPartition(storeTopicName3, 1));
            ProcessorStateManager stateMgr = new ProcessorStateManager(applicationId, 0, sourcePartitions, baseDir, restoreConsumer, true); // standby
            try {
                restoreConsumer.reset();

                stateMgr.register(store1, true, store1.stateRestoreCallback);
                stateMgr.register(store2, true, store2.stateRestoreCallback);
                stateMgr.register(store3, true, store3.stateRestoreCallback);

                Map<TopicPartition, Long> changeLogOffsets = stateMgr.checkpointedOffsets();

                assertEquals(3, changeLogOffsets.size());
                assertTrue(changeLogOffsets.containsKey(partition1));
                assertTrue(changeLogOffsets.containsKey(partition2));
                assertTrue(changeLogOffsets.containsKey(partition3));
                assertEquals(lastCheckpointedOffset, (long) changeLogOffsets.get(partition1));
                assertEquals(-1L, (long) changeLogOffsets.get(partition2));
                assertEquals(-1L, (long) changeLogOffsets.get(partition3));

            } finally {
                stateMgr.close(Collections.<TopicPartition, Long>emptyMap());
            }

        } finally {
            Utils.delete(baseDir);
        }
    }