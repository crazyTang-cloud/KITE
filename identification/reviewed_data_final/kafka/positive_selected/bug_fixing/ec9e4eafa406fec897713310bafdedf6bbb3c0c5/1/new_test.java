    public void shouldNotAllowToAddGlobalStoreWithSourceNameEqualsProcessorName() {
        final String sameNameForSourceAndProcessor = "sameName";
        final TopologyBuilder topologyBuilder = new TopologyBuilder()
            .addGlobalStore(new MockStateStoreSupplier("anyName", false, false),
                sameNameForSourceAndProcessor,
                null,
                null,
                "anyTopicName",
                sameNameForSourceAndProcessor,
                new MockProcessorSupplier());
    }