    public void testProducerConfigsWithoutOverrides() {
        assertEquals(defaultProducerConfigs, Worker.producerConfigs(config));
    }