	public void shouldConvertFromRecordToJson() {
		this.schema.setMappings("firstname", "lastname");

		PactRecord record = new PactRecord();
		record.setField(0, new JsonNodeWrapper(TextNode.valueOf("testfn")));
		record.setField(1, new JsonNodeWrapper(TextNode.valueOf("testln")));
		record.setField(2, new JsonNodeWrapper(new ObjectNode()));

		IJsonNode result = this.schema.recordToJson(record, null);
		IJsonNode expected = new ObjectNode().put("firstname", TextNode.valueOf("testfn"))
			.put("lastname", TextNode.valueOf("testln"));

		Assert.assertEquals(expected, result);
	}