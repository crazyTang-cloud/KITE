	public Operator clone() {
		try {
			return (Operator) super.clone();
		} catch (final CloneNotSupportedException e) {
			// cannot happen
			return null;
		}
	}