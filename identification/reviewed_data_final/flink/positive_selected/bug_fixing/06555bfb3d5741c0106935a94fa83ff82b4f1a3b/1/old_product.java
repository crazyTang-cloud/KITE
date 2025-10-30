	public int[] indicesOf(EvaluationExpression expression) {
		int index = this.mappings.indexOf(expression);
		if (index == -1)
			throw new IllegalArgumentException("Field not found.");
		return new int[] { index };
	}