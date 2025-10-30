	public Pattern<T, T> followedBy(final String name) {
		return new Pattern<>(name, this, ConsumingStrategy.SKIP_TILL_NEXT);
	}