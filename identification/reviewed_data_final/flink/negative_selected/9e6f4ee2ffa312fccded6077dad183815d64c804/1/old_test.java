	public void shouldAggregate() {
		final IJsonNode result = new AggregationExpression(DefaultFunctions.AVERAGE).evaluate(createArrayNode(2, 4),
			null, this.context);
		Assert.assertTrue(result instanceof INumericNode);
		Assert.assertEquals(3.0, ((INumericNode) result).getDoubleValue());
	}