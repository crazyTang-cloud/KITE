    public void testProducerConfigsWithoutOverrides() {
        Map<String, String> expectedConfigs = new HashMap<>(defaultProducerConfigs);
        expectedConfigs.put("client.id", "connector-producer-job-0");
        assertEquals(expectedConfigs, Worker.producerConfigs("connector-producer-" + TASK_ID, config));
    }