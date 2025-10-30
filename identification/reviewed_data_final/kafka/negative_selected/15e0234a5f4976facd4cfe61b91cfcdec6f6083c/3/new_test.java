    public void shouldAddInternalTopicConfigWithCleanupPolicyDeleteForInternalTopics() throws Exception {
        final TopologyBuilder builder = new TopologyBuilder();
        builder.setApplicationId("appId");
        builder.addInternalTopic("foo");
        builder.addSource("source", "foo");
        final TopicsInfo topicsInfo = builder.topicGroups().values().iterator().next();
        final InternalTopicConfig topicConfig = topicsInfo.repartitionSourceTopics.get("appId-foo");
        final Properties properties = topicConfig.toProperties(0);
        assertEquals("appId-foo", topicConfig.name());
        assertEquals("delete", properties.getProperty(InternalTopicManager.CLEANUP_POLICY_PROP));
        assertEquals(1, properties.size());
    }