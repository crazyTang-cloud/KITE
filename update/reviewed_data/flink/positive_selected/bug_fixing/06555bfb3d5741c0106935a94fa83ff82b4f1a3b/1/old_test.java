	public void shouldProvideTheCorrectIndex() {
		int[] expected = { 1 };
		EvaluationExpression exp = new ArithmeticExpression(new ArrayAccess(0),
			ArithmeticExpression.ArithmeticOperator.MULTIPLICATION, new ArrayAccess(1));

		int[] result = this.schema.indicesOf(exp);

		// has to do this workaround because Assert.assertEquals(expected, result); fails
		Assert.assertEquals(expected.length, result.length);
		for (int i = 0; i < expected.length; i++) {
			Assert.assertEquals(expected[i], result[i]);
		}
	}