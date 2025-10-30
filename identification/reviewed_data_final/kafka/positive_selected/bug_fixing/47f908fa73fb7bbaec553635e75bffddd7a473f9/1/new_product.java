    public static PartitionAssignor.Subscription deserializeSubscription(ByteBuffer buffer,
                                                                         Optional<String> groupInstanceId) {
        Struct header = CONSUMER_PROTOCOL_HEADER_SCHEMA.read(buffer);
        Short version = header.getShort(VERSION_KEY_NAME);

        if (version < CONSUMER_PROTOCOL_V0)
            throw new SchemaException("Unsupported subscription version: " + version);

        switch (version) {
            case CONSUMER_PROTOCOL_V0:
                return deserializeSubscriptionV0(buffer, groupInstanceId);

            case CONSUMER_PROTOCOL_V1:
                return deserializeSubscriptionV1(buffer, groupInstanceId);

            // assume all higher versions can be parsed as V1
            default:
                return deserializeSubscriptionV1(buffer, groupInstanceId);
        }
    }