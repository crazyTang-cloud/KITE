	public void shouldProperlyReadSingleValue() throws IOException {
		File file = File.createTempFile("jsonInputFormatTest", null);
		file.delete();
		OutputStreamWriter jsonWriter = new OutputStreamWriter(new FileOutputStream(file));
		jsonWriter.write("{\"array\": [{\"id\": 1}, {\"id\": 2}, {\"id\": 3}, {\"id\": 4}, {\"id\": 5}]}");
		jsonWriter.close();

		JsonInputFormat inputFormat = FormatUtil.createInputFormat(JsonInputFormat.class, file.toURI()
			.toString(), null);
		KeyValuePair<PactLong, PactJsonObject> pair = inputFormat.createPair();

		if (!inputFormat.reachedEnd()) {
			if (!inputFormat.nextPair(pair))
				Assert.fail("one value expected expected: " + pair);
		}

		if (!inputFormat.reachedEnd()) {
			Assert.assertTrue("no more values but reachedEnd did not return false", inputFormat.nextPair(pair));
			Assert.fail("value unexpected: " + pair);
		}

		JsonNode arrayNode = pair.getValue().getValue().get("array");
		Assert.assertNotNull("could not find top level node", arrayNode);
		for (int index = 1; index <= 5; index++) {
			Assert.assertNotNull("could not find array element " + index, arrayNode.get(index - 1));
			Assert.assertEquals("other order expected", index, arrayNode.get(index - 1).get("id").getIntValue());
		}
	}