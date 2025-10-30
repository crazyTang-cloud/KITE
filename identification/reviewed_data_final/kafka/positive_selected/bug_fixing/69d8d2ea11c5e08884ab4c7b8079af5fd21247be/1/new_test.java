    public void testOptionsDoesNotIncludeWadlOutput() {
        Map<String, String> configMap = new HashMap<>(baseWorkerProps());
        DistributedConfig workerConfig = new DistributedConfig(configMap);

        EasyMock.expect(herder.plugins()).andStubReturn(plugins);
        EasyMock.expect(plugins.newPlugins(Collections.emptyList(),
            workerConfig,
            ConnectRestExtension.class))
            .andStubReturn(Collections.emptyList());
        PowerMock.replayAll();

        server = new RestServer(workerConfig);
        server.start(new HerderProvider(herder), herder.plugins());

        Response response = request("/connectors")
            .accept(MediaType.WILDCARD)
            .options();
        Assert.assertEquals(MediaType.TEXT_PLAIN_TYPE, response.getMediaType());
        Assert.assertArrayEquals(
            response.getAllowedMethods().toArray(new String[0]),
            response.readEntity(String.class).split(", ")
        );

        PowerMock.verifyAll();
    }