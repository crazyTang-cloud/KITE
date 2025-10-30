    public void formatMethodResponseShouldWorkWhenNullJmapResponse() {
        String expectedMethod = "unknwonMethod";
        String expectedClientId = "#1";
        String expectedId = "myId";

        ObjectNode parameters = new ObjectNode(new JsonNodeFactory(false));
        parameters.put("id", expectedId);
        JsonNode[] nodes = new JsonNode[] { new ObjectNode(new JsonNodeFactory(false)).textNode(expectedMethod),
                parameters,
                new ObjectNode(new JsonNodeFactory(false)).textNode(expectedClientId)} ;

        JmapResponseWriterImpl jmapResponseWriterImpl = new JmapResponseWriterImpl(ImmutableSet.of(new Jdk8Module()));
        ProtocolResponse response = jmapResponseWriterImpl.formatMethodResponse(ProtocolRequest.deserialize(nodes), null);

        assertThat(response.getMethod()).isEqualTo(expectedMethod);
        assertThat(response.getResults().findValue("id").asText()).isEqualTo(expectedId);
        assertThat(response.getClientId()).isEqualTo(expectedClientId);
    }