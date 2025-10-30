	public void shouldAddJavaFunctions() {
		this.registry.register(JavaFunctions.class);

		Assert.assertEquals("should have been 2 functions", 2, this.registry.getRegisteredFunctions().size());
		for (final Function function : this.registry.getRegisteredFunctions().values())
			Assert.assertEquals("should have been a java function", JavaFunction.class, function.getClass());

		Assert.assertEquals("should have been 5 count signatures", 5,
			((JavaFunction) this.registry.getFunction("count"))
				.getSignatures().size());
		Assert.assertEquals("should have been 1 sum signatures", 1, ((JavaFunction) this.registry.getFunction("sum"))
			.getSignatures().size());
	}