	public Pattern<T, T> next(final String name) {
		return new Pattern<T, T>(name, this, ConsumingStrategy.STRICT);
	}