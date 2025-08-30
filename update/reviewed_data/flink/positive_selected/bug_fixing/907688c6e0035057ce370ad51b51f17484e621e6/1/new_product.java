	public IJsonNode evaluate(final IJsonNode node, IJsonNode target, final EvaluationContext context) {
		if (TypeCoercer.INSTANCE.coerce(this.ifClause.evaluate(node, null, context), BooleanNode.class) == BooleanNode.TRUE)
			return this.ifExpression.evaluate(node, null, context);
		return this.thenExpression.evaluate(node, null, context);
	}