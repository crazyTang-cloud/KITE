	public void shouldParseArrays() throws IOException {
		JsonParser parser = new JsonParser(this.value);
		JsonNode result = null;
		for (int i = 0; i < this.steps; i++) {
			result = parser.readValueAsTree();
		}
		Assert.assertEquals(this.expectedResult, result);

	}