	public Pattern<T, F> where(IterativeCondition<F> condition) {
		ClosureCleaner.clean(condition, true);

		if (this.condition == null) {
			this.condition = condition;
		} else {
			this.condition = new AndCondition<>(this.condition, condition);
		}
		return this;
	}