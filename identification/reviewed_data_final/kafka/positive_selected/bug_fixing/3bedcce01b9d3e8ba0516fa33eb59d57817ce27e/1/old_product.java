    <K, V> void send(final String topic,
                     K key,
                     V value,
                     Integer partition,
                     Long timestamp,
                     Serializer<K> keySerializer,
                     Serializer<V> valueSerializer,
                     StreamPartitioner<? super K, ? super V> partitioner);

    void flush();

    void close();

    Map<TopicPartition, Long> offsets();

    /**
     * A supplier of a {@link RecordCollectorImpl} instance.