    public void shouldCloseCleanlyWithSuspendedTaskAndEOS() {
        final String topic = "topic";

        final Deserializer<byte[]> deserializer = Serdes.ByteArray().deserializer();
        final Serializer<byte[]> serializer = Serdes.ByteArray().serializer();

        final MockConsumer<byte[], byte[]> consumer =
            new MockConsumer<>(OffsetResetStrategy.EARLIEST);
        final MockProducer<byte[], byte[]> producer =
            new MockProducer<>(false, serializer, serializer);

        final MockSourceNode<byte[], byte[]> source = new MockSourceNode<>(
            new String[] {"topic"},
            deserializer,
            deserializer);

        final ChangelogReader changelogReader = new MockChangelogReader();

        final ProcessorTopology topology = new ProcessorTopology(
            Collections.singletonList(source),
            Collections.singletonMap(topic, source),
            Collections.emptyMap(),
            Collections.emptyList(),
            Collections.emptyList(),
            Collections.emptyMap(),
            Collections.emptySet());

        final Set<TopicPartition> partitions = Collections.singleton(
            new TopicPartition(topic, 1));

        final Metrics metrics = new Metrics(new MetricConfig().recordLevel(RecordingLevel.DEBUG));

        final StreamsMetricsImpl streamsMetrics = new MockStreamsMetrics(metrics);

        final MockTime time = new MockTime();

        final StateDirectory stateDirectory = new StateDirectory(
            StreamTaskTest.createConfig(true),
            time,
            true);

        final StreamTask task = new StreamTask(
            new TaskId(0, 0),
            partitions,
            topology,
            consumer,
            changelogReader,
            StreamTaskTest.createConfig(true),
            streamsMetrics,
            stateDirectory,
            null,
            time,
            () -> producer);

        assignedTasks.addNewTask(task);
        assignedTasks.initializeNewTasks();
        assertNull(assignedTasks.suspendOrCloseTasks(assignedTasks.allAssignedTaskIds(), revokedChangelogs));

        assignedTasks.shutdown(true);
    }