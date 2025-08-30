	public <S extends F> Pattern<T, S> subtype(final Class<S> subtypeClass) {
		if (filterFunction == null) {
			this.filterFunction = new SubtypeFilterFunction<F>(subtypeClass);
		} else {
			this.filterFunction = new AndFilterFunction<F>(this.filterFunction, new SubtypeFilterFunction<F>(subtypeClass));
		}

		@SuppressWarnings("unchecked")
		Pattern<T, S> result = (Pattern<T, S>) this;

		return result;
	}