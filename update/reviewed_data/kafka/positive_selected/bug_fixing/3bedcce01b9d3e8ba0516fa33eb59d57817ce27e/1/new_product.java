    <K, V> void send(final String topic,
                     final K key,
                     final V value,
                     final Long timestamp,
                     final Serializer<K> keySerializer,
                     final Serializer<V> valueSerializer,
                     final StreamPartitioner<? super K, ? super V> partitioner);

    void flush();

    void close();

    Map<TopicPartition, Long> offsets();

    /**
     * A supplier of a {@link RecordCollectorImpl} instance.