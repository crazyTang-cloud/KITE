	public Pattern<T, F> times(int times) {
		checkIfQuantifierApplied();
		Preconditions.checkArgument(times > 0, "You should give a positive number greater than 0.");
		this.quantifier = Quantifier.TIMES();
		this.times = times;
		return this;
	}