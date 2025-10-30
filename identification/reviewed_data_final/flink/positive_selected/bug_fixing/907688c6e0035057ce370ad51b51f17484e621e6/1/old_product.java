	public IJsonNode evaluate(final IJsonNode node, final EvaluationContext context) {
		if (TypeCoercer.INSTANCE.coerce(this.ifClause.evaluate(node, context), BooleanNode.class) == BooleanNode.TRUE)
			return this.ifExpression.evaluate(node, context);
		return this.thenExpression.evaluate(node, context);
	}