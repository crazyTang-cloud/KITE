	public void shouldProvideTheCorrectIndex() {
		final IntSet expected = IntSets.singleton(1);
		final EvaluationExpression exp = new ArithmeticExpression(new ArrayAccess(0),
			ArithmeticExpression.ArithmeticOperator.MULTIPLICATION, new ArrayAccess(1));

		final IntSet result = this.schema.indicesOf(exp);

		// has to do this workaround because Assert.assertEquals(expected, result); fails
		Assert.assertEquals(expected, result);
	}