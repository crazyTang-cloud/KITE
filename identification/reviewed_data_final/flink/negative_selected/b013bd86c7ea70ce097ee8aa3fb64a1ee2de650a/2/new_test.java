	public void shouldInvokeFallbackJavaFunction() {
		this.registry.register(JavaFunctions.class);

		Assert.assertSame(GENERIC_NODE,
			this.registry.evaluate("count", JsonUtil.NODE_FACTORY.objectNode(), this.context));
	}