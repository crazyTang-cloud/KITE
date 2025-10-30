	public void shouldEvaluateMappings() {
		final ObjectCreation.Mapping mapping = new ObjectCreation.Mapping("testname", new InputSelection(0));
		ObjectNode result = createObjectNode("fieldname", "test");

		mapping.evaluate(result, (JsonNode) createArrayNode("1", "2"), this.context);
		mapping.evaluate(result, (JsonNode) createArrayNode("3", "4"), this.context);

		Assert.assertEquals(createObjectNode("fieldname", "test", "testname", "3"), result);
	}