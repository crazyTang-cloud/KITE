	public Pattern<T, F> oneOrMore(final boolean eager) {
		checkIfQuantifierApplied();
		if (eager) {
			this.quantifier = Quantifier.ONE_OR_MORE_EAGER;
		} else {
			this.quantifier = Quantifier.ONE_OR_MORE_COMBINATIONS;
		}
		return this;
	}