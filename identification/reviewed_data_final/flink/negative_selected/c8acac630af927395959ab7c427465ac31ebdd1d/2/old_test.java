	public void shouldCalculateAvgWithDifferentNodes() {
		BuiltinFunctions.AVERAGE.initialize();

		for (int i = 1; i < 500; i++) {
			BuiltinFunctions.AVERAGE.aggregate((i % 2 == 0) ? IntNode.valueOf(i) : DoubleNode.valueOf(i),
				this.context);
		}

		Assert.assertEquals(DoubleNode.valueOf(250), BuiltinFunctions.AVERAGE.getFinalAggregate());
	}