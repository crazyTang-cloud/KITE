	public void shouldInvokeExactMatchingJavaFunction() {
		this.registry.register(JavaFunctions.class);

		Assert.assertSame(TWO_INT_NODE,
			this.registry.evaluate("count", JsonUtils.asArray(JsonUtils.NODE_FACTORY.numberNode(1),
				JsonUtils.NODE_FACTORY.numberNode(2)), this.context));
	}