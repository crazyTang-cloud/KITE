	public static JsonNode sort(final JsonNode node) {
		final List<JsonNode> nodes = new ArrayList<JsonNode>();
		for (final JsonNode jsonNode : node)
			nodes.add(jsonNode);
		Collections.sort(nodes, JsonNodeComparator.INSTANCE);
		final ArrayNode arrayNode = new ArrayNode(null);
		arrayNode.addAll(nodes);
		return arrayNode;
	}