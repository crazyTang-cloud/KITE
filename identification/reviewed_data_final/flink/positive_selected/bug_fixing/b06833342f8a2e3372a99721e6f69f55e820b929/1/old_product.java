		public Iterator<KeyValuePair<JsonNode, JsonNode>> iterator() {
			return new ConversionIterator<KeyValuePair<JsonNode, JsonNode>, KeyValuePair<JsonNode, JsonNode>>(
				this.pairs.iterator()) {
				@Override
				protected KeyValuePair<JsonNode, JsonNode> convert(KeyValuePair<JsonNode, JsonNode> inputObject) {
					return new KeyValuePair<JsonNode, JsonNode>(SopremoUtil.unwrap(inputObject.getKey()),
						SopremoUtil.unwrap(inputObject.getValue()));
				}
			};
		}