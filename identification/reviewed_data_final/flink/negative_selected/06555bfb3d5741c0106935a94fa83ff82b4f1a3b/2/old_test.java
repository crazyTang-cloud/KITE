	public void shouldConvertFromRecordToJson() {
		PactRecord record = new PactRecord();
		this.schema.setTailSize(4);

		record.setField(0, SopremoUtil.wrap(new ArrayNode(IntNode.valueOf(0))));
		record.setField(1, SopremoUtil.wrap(IntNode.valueOf(1)));
		record.setField(2, SopremoUtil.wrap(IntNode.valueOf(2)));		
		record.setField(3, SopremoUtil.wrap(IntNode.valueOf(3)));
		record.setField(4, SopremoUtil.wrap(IntNode.valueOf(4)));

		
		IArrayNode expected = new ArrayNode(IntNode.valueOf(0), IntNode.valueOf(1), IntNode.valueOf(2), IntNode.valueOf(3), IntNode.valueOf(4));
		IJsonNode result = this.schema.recordToJson(record, null);

		Assert.assertEquals(expected, result);
	}