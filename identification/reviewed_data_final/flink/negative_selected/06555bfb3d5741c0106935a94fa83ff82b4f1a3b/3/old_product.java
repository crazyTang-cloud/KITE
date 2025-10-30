	public IJsonNode recordToJson(PactRecord record, IJsonNode target) {
		IJsonNode source = SopremoUtil.unwrap(record.getField(this.mappings.size(), JsonNodeWrapper.class));

		if (target == null)
			return source;
		return this.reuseTargetNode(target, source);
	}