	public IJsonNode evaluate(final IJsonNode nodes, final IJsonNode target, final EvaluationContext context) {
		this.aggregator = this.function.initialize(this.aggregator);
		for (final IJsonNode node : (IArrayNode) nodes)
			this.aggregator =
				this.function.aggregate(this.preprocessing.evaluate(node, context), this.aggregator, context);
		return this.function.getFinalAggregate(this.aggregator, target);
	}