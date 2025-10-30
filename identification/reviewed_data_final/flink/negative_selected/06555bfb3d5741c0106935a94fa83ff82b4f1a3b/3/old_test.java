	public void shouldUseTargetNodeIfProvided() {
		PactRecord record = new PactRecord(3);
		record.setField(2, this.array);
		ArrayNode target = new ArrayNode();

		IJsonNode result = this.schema.recordToJson(record, target);

		Assert.assertSame(target, result);
		Assert.assertEquals(this.array, result);
	}