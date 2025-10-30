    public void shouldAddSourceWithoutOffsetReset() {
        final TopologyBuilder builder = new TopologyBuilder();
        final Serde<String> stringSerde = Serdes.String();
        final Pattern expectedPattern = Pattern.compile("test-topic");

        builder.addSource("source", stringSerde.deserializer(), stringSerde.deserializer(), "test-topic");

        assertEquals(expectedPattern.pattern(), builder.sourceTopicPattern().pattern());
        assertEquals(builder.earliestResetTopicsPattern().pattern(), "");
        assertEquals(builder.latestResetTopicsPattern().pattern(), "");
    }