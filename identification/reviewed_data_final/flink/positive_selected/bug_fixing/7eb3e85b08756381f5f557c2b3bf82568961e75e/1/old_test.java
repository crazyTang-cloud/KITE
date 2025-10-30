	public void shouldParseArrays() throws IOException {
		JsonNode result = new JsonParser(this.value).readValueAsTree();
		Assert.assertEquals(this.expectedResult, result);
	}