		protected void evaluate(final ObjectNode transformedNode, final JsonNode node, final EvaluationContext context) {
			final JsonNode value = this.expression.evaluate(node, context);
			// if (!value.isNull())
			transformedNode.put(this.target, value);
		}