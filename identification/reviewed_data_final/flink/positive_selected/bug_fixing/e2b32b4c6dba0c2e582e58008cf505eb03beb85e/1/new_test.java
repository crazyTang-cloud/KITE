	public void shouldConvertFromJsonToRecordWithOthers() {
		this.schema.setHeadSize(2);
		this.schema.setTailSize(2);
		IArrayNode array = new ArrayNode(IntNode.valueOf(1), IntNode.valueOf(2), IntNode.valueOf(3),
			IntNode.valueOf(4), IntNode.valueOf(5));
		PactRecord result = this.schema.jsonToRecord(array, null, null);

		PactRecord expected = new PactRecord(5);
		expected.setField(0, SopremoUtil.wrap(IntNode.valueOf(1)));
		expected.setField(1, SopremoUtil.wrap(IntNode.valueOf(2)));
		expected.setField(3, SopremoUtil.wrap(IntNode.valueOf(4)));
		expected.setField(4, SopremoUtil.wrap(IntNode.valueOf(5)));
		// others field
		expected.setField(2, SopremoUtil.wrap(new ArrayNode(IntNode.valueOf(3))));

		Assert.assertTrue(PactRecordEqualer.recordsEqual(expected, result, this.schema.getPactSchema()));
	}