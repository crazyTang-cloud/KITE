	public Pattern<T, F> or(FilterFunction<F> orFilterFunction) {
		ClosureCleaner.clean(orFilterFunction, true);

		if (this.filterFunction == null) {
			this.filterFunction = orFilterFunction;
		} else {
			this.filterFunction = new OrFilterFunction<>(this.filterFunction, orFilterFunction);
		}

		return this;
	}