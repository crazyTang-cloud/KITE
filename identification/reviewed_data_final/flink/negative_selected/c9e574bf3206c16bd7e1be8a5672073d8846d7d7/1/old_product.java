	public Pattern<T, F> times(int times) {
		checkIfNoNotPattern();
		checkIfQuantifierApplied();
		Preconditions.checkArgument(times > 0, "You should give a positive number greater than 0.");
		this.quantifier = Quantifier.TIMES(quantifier.getConsumingStrategy());
		this.times = times;
		return this;
	}