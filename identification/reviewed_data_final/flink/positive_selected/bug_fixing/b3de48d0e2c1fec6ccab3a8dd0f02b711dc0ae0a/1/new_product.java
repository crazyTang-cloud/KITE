	public Pattern<T, F> oneOrMore() {
		checkIfQuantifierApplied();
		this.quantifier = Quantifier.ONE_OR_MORE();
		return this;
	}