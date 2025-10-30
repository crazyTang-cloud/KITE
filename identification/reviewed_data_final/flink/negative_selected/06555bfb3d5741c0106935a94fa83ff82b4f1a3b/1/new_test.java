	public void shouldConvertFromJsonToRecordWithOthers() {
		final TailArraySchema schema = new TailArraySchema(2);
		final IArrayNode array = new ArrayNode(IntNode.valueOf(1), IntNode.valueOf(2), IntNode.valueOf(3),
			IntNode.valueOf(4), IntNode.valueOf(5));
		final PactRecord result = schema.jsonToRecord(array, null, null);

		final PactRecord expected = new PactRecord(3);
		expected.setField(1, SopremoUtil.wrap(IntNode.valueOf(4)));
		expected.setField(2, SopremoUtil.wrap(IntNode.valueOf(5)));
		// others field
		expected.setField(0,
			SopremoUtil.wrap(new ArrayNode(IntNode.valueOf(1), IntNode.valueOf(2), IntNode.valueOf(3))));

		Assert.assertTrue(PactRecordEqualer.recordsEqual(expected, result, schema.getPactSchema()));
	}