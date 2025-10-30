	public void shouldEvaluateIntNodes() {
		final IJsonNode result = new TernaryExpression(new ConstantExpression(IntNode.valueOf(0)),
			new ConstantExpression(IntNode.valueOf(0))).evaluate(IntNode.valueOf(42), null, this.context);

		Assert.assertEquals(NullNode.getInstance(), result);
	}