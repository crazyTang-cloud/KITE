	public Pattern<T, F> oneOrMore() {
		checkIfNoNotPattern();
		checkIfQuantifierApplied();
		this.quantifier = Quantifier.oneOrMore(quantifier.getConsumingStrategy());
		return this;
	}