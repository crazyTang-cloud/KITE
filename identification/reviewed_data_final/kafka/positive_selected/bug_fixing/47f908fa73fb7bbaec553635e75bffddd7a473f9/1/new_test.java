    public void deserializeNewSubscriptionWithOldVersion() {
        Subscription subscription = new Subscription((short) 1,
                                                     Arrays.asList("foo", "bar"),
                                                     null, Collections.singletonList(tp2),
                                                     Optional.empty());
        ByteBuffer buffer = ConsumerProtocol.serializeSubscription(subscription);
        // ignore the version assuming it is the old byte code, as it will blindly deserialize as V0
        Struct header = CONSUMER_PROTOCOL_HEADER_SCHEMA.read(buffer);
        header.getShort(VERSION_KEY_NAME);
        Subscription parsedSubscription = ConsumerProtocol.deserializeSubscriptionV0(buffer, Optional.empty());
        assertEquals(subscription.topics(), parsedSubscription.topics());
        assertNull(parsedSubscription.userData());
        assertTrue(parsedSubscription.ownedPartitions().isEmpty());
        assertFalse(parsedSubscription.groupInstanceId().isPresent());
    }