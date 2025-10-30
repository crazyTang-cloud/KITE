	public IJsonNode recordToJson(final PactRecord record, final IJsonNode target) {
		final IJsonNode source = SopremoUtil.unwrap(record.getField(this.mappings.size(), JsonNodeWrapper.class));

		if (target == null)
			return source;
		return this.reuseTargetNode(target, source);
	}