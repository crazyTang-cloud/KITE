	public JsonNode evaluate(String functionName, JsonNode node, EvaluationContext context) {
		return this.getFunction(functionName).evaluate(node, context);
	}