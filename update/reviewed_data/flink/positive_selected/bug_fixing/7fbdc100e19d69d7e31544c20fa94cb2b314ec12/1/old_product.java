	public Pattern<T, F> where(FilterFunction<F> newFilterFunction) {
		ClosureCleaner.clean(newFilterFunction, true);

		if (this.filterFunction == null) {
			this.filterFunction = newFilterFunction;
		} else {
			this.filterFunction = new AndFilterFunction<F>(this.filterFunction, newFilterFunction);
		}

		return this;
	}