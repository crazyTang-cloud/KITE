	public void shouldConvertFromRecordToJson() {
		final PactRecord record = new PactRecord();
		final TailArraySchema schema = new TailArraySchema(4);

		record.setField(0, SopremoUtil.wrap(new ArrayNode(IntNode.valueOf(0))));
		record.setField(1, SopremoUtil.wrap(IntNode.valueOf(1)));
		record.setField(2, SopremoUtil.wrap(IntNode.valueOf(2)));
		record.setField(3, SopremoUtil.wrap(IntNode.valueOf(3)));
		record.setField(4, SopremoUtil.wrap(IntNode.valueOf(4)));

		final IArrayNode expected = new ArrayNode(IntNode.valueOf(0), IntNode.valueOf(1), IntNode.valueOf(2),
			IntNode.valueOf(3), IntNode.valueOf(4));
		final IJsonNode result = schema.recordToJson(record, null);

		Assert.assertEquals(expected, result);
	}