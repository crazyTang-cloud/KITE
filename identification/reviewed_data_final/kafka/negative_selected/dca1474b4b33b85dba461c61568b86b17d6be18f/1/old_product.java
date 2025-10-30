    public void makeReady(final Map<String, InternalTopicConfig> topics) {
        final Map<String, Integer> existingTopicPartitions = getNumPartitions(topics.keySet(), true);
        final Set<InternalTopicConfig> topicsToBeCreated = validateTopicPartitions(topics.values(), existingTopicPartitions);
        if (topicsToBeCreated.size() > 0) {
            final Set<NewTopic> newTopics = new HashSet<>();

            for (final InternalTopicConfig internalTopicConfig : topicsToBeCreated) {
                final Map<String, String> topicConfig = internalTopicConfig.getProperties(defaultTopicConfigs, windowChangeLogAdditionalRetention);

                log.debug("Going to create topic {} with {} partitions and config {}.",
                        internalTopicConfig.name(),
                        internalTopicConfig.numberOfPartitions(),
                        topicConfig);

                newTopics.add(
                    new NewTopic(
                        internalTopicConfig.name(),
                        internalTopicConfig.numberOfPartitions(),
                        replicationFactor)
                    .configs(topicConfig));
            }

            int remainingRetries = retries;
            boolean retry;
            do {
                retry = false;

                final CreateTopicsResult createTopicsResult = adminClient.createTopics(newTopics);

                final Set<String> createTopicNames = new HashSet<>();
                for (final Map.Entry<String, KafkaFuture<Void>> createTopicResult : createTopicsResult.values().entrySet()) {
                    try {
                        createTopicResult.getValue().get();
                        createTopicNames.add(createTopicResult.getKey());
                    } catch (final ExecutionException couldNotCreateTopic) {
                        final Throwable cause = couldNotCreateTopic.getCause();
                        final String topicName = createTopicResult.getKey();

                        if (cause instanceof TimeoutException) {
                            retry = true;
                            log.debug("Could not get number of partitions for topic {} due to timeout. " +
                                "Will try again (remaining retries {}).", topicName, remainingRetries - 1);
                        } else if (cause instanceof TopicExistsException) {
                            createTopicNames.add(createTopicResult.getKey());
                            log.info(String.format("Topic %s exist already: %s",
                                topicName,
                                couldNotCreateTopic.getMessage()));
                        } else {
                            throw new StreamsException(String.format("Could not create topic %s.", topicName),
                                couldNotCreateTopic);
                        }
                    } catch (final InterruptedException fatalException) {
                        Thread.currentThread().interrupt();
                        log.error(INTERRUPTED_ERROR_MESSAGE, fatalException);
                        throw new IllegalStateException(INTERRUPTED_ERROR_MESSAGE, fatalException);
                    }
                }

                if (retry) {
                    final Iterator<NewTopic> it = newTopics.iterator();
                    while (it.hasNext()) {
                        if (createTopicNames.contains(it.next().name())) {
                            it.remove();
                        }
                    }

                    continue;
                }

                return;
            } while (remainingRetries-- > 0);

            final String timeoutAndRetryError = "Could not create topics. " +
                "This can happen if the Kafka cluster is temporary not available. " +
                "You can increase admin client config `retries` to be resilient against this error.";
            log.error(timeoutAndRetryError);
            throw new StreamsException(timeoutAndRetryError);
        }
    }