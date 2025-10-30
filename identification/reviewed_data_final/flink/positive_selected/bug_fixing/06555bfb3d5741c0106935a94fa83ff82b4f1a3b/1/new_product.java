	public IntSet indicesOf(final EvaluationExpression expression) {
		final int index = this.mappings.indexOf(expression);
		if (index == -1)
			throw new IllegalArgumentException("Field not found.");
		return IntSets.singleton(index);
	}