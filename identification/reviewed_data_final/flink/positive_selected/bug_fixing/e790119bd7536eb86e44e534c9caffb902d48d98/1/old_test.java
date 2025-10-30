	public void shouldCreateIteratorCorrectly() {
		int index = 0;
		Iterator<SopremoExpression<EvaluationContext>> it = new ArrayCreation(new ConstantExpression(
			IntNode.valueOf(0)), new ConstantExpression(
			IntNode.valueOf(1)), new ConstantExpression(IntNode.valueOf(2)),
			new ConstantExpression(IntNode.valueOf(3)), new ConstantExpression(IntNode.valueOf(4))).iterator();

		while (it.hasNext()) {
			Assert.assertEquals(new ConstantExpression(IntNode.valueOf(index++)), it.next());
		}
	}