    public static StreamThread create(final InternalTopologyBuilder builder,
                                      final StreamsConfig config,
                                      final KafkaClientSupplier clientSupplier,
                                      final AdminClient adminClient,
                                      final UUID processId,
                                      final String clientId,
                                      final Metrics metrics,
                                      final Time time,
                                      final StreamsMetadataState streamsMetadataState,
                                      final long cacheSizeBytes,
                                      final StateDirectory stateDirectory,
                                      final StateRestoreListener userStateRestoreListener) {

        final String threadClientId = clientId + "-StreamThread-" + STREAM_THREAD_ID_SEQUENCE.getAndIncrement();
        final StreamsMetricsThreadImpl streamsMetrics = new StreamsMetricsThreadImpl(metrics,
                                                                                     "stream-metrics",
                                                                                     "thread." + threadClientId,
                                                                                     Collections.singletonMap("client-id",
                                                                                                              threadClientId));

        final String logPrefix = String.format("stream-thread [%s] ", threadClientId);
        final LogContext logContext = new LogContext(logPrefix);
        final Logger log = logContext.logger(StreamThread.class);

        if (config.getLong(StreamsConfig.CACHE_MAX_BYTES_BUFFERING_CONFIG) < 0) {
            log.warn("Negative cache size passed in thread. Reverting to cache size of 0 bytes");
        }
        final ThreadCache cache = new ThreadCache(logContext, cacheSizeBytes, streamsMetrics);

        final boolean eosEnabled = StreamsConfig.EXACTLY_ONCE.equals(config.getString(StreamsConfig.PROCESSING_GUARANTEE_CONFIG));

        log.info("Creating restore consumer client");
        final Map<String, Object> consumerConfigs = config.getRestoreConsumerConfigs(threadClientId);
        final Consumer<byte[], byte[]> restoreConsumer = clientSupplier.getRestoreConsumer(consumerConfigs);
        final StoreChangelogReader changelogReader = new StoreChangelogReader(restoreConsumer,
                                                                              userStateRestoreListener,
                                                                              logContext);

        Producer<byte[], byte[]> threadProducer = null;
        if (!eosEnabled) {
            final Map<String, Object> producerConfigs = config.getProducerConfigs(threadClientId);
            log.info("Creating shared producer client");
            threadProducer = clientSupplier.getProducer(producerConfigs);
        }

        final AbstractTaskCreator activeTaskCreator = new TaskCreator(builder,
                                                                      config,
                                                                      streamsMetrics,
                                                                      stateDirectory,
                                                                      streamsMetrics.taskCreatedSensor,
                                                                      changelogReader,
                                                                      cache,
                                                                      time,
                                                                      clientSupplier,
                                                                      threadProducer,
                                                                      threadClientId,
                                                                      log);
        final AbstractTaskCreator standbyTaskCreator = new StandbyTaskCreator(builder,
                                                                              config,
                                                                              streamsMetrics,
                                                                              stateDirectory,
                                                                              streamsMetrics.taskCreatedSensor,
                                                                              changelogReader,
                                                                              time,
                                                                              log);
        final TaskManager taskManager = new TaskManager(changelogReader,
                                                        logPrefix,
                                                        restoreConsumer,
                                                        activeTaskCreator,
                                                        standbyTaskCreator,
                                                        new AssignedStreamsTasks(logContext),
                                                        new AssignedStandbyTasks(logContext));

        return new StreamThread(builder,
                                clientId,
                                threadClientId,
                                config,
                                processId,
                                time,
                                streamsMetadataState,
                                taskManager,
                                streamsMetrics,
                                clientSupplier,
                                restoreConsumer,
                                adminClient,
                                stateDirectory);


    }