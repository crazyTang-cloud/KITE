	public Operator clone() {
		try {
			return (Operator) super.clone();
		} catch (CloneNotSupportedException e) {
			// cannot happen
			return null;
		}
	}