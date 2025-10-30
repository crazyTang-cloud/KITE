	public Pattern<T, F> oneOrMore() {
		checkIfNoNotPattern();
		checkIfQuantifierApplied();
		this.quantifier = Quantifier.ONE_OR_MORE(quantifier.getConsumingStrategy());
		return this;
	}