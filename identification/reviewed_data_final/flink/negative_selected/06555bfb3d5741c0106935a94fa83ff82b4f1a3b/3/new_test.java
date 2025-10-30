	public void shouldUseTargetNodeIfProvided() {
		final PactRecord record = new PactRecord(3);
		record.setField(2, this.array);
		final ArrayNode target = new ArrayNode();

		final IJsonNode result = this.schema.recordToJson(record, target);

		Assert.assertSame(target, result);
		Assert.assertEquals(this.array, result);
	}