	public JsonNode evaluate(final String functionName, final JsonNode node, final EvaluationContext context) {
		return this.getFunction(functionName).evaluate(node, context);
	}