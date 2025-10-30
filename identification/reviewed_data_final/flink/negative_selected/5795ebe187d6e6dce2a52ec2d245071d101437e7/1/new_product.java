	public Pattern<T, T> next(final String name) {
		return new Pattern<>(name, this, ConsumingStrategy.STRICT);
	}