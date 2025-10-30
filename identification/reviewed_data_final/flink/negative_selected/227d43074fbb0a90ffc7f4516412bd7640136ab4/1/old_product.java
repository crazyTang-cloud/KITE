	public IJsonNode evaluate(final IJsonNode node, IJsonNode target, final EvaluationContext context) {
		final IJsonNode[] params = new IJsonNode[this.paramExprs.size()];
		for (int index = 0; index < params.length; index++)
			params[index] = this.paramExprs.get(index).evaluate(node, context);

		final SopremoMethod method = context.getFunctionRegistry().findMethod(this.function);
		if (method == null)
			throw new EvaluationException(String.format("Unknown function %s", this.function));
		return method.call(JsonUtil.asArray(params), target, context);
	}