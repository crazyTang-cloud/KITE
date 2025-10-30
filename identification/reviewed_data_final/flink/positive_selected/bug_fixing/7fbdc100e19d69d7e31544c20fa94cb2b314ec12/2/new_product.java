	public Pattern<T, F> or(IterativeCondition<F> condition) {
		ClosureCleaner.clean(condition, true);

		if (this.condition == null) {
			this.condition = condition;
		} else {
			this.condition = new OrCondition<>(this.condition, condition);
		}
		return this;
	}