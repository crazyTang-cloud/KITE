	public Operator<Self> clone() {
		try {
			@SuppressWarnings("unchecked")
			Operator<Self> clone = (Operator<Self>) super.clone();
			clone.inputs = new ArrayList<Operator<Self>.Output>(this.inputs);
			clone.outputs = new ArrayList<Operator<Self>.Output>(this.outputs);
			return clone;
		} catch (final CloneNotSupportedException e) {
			// cannot happen
			return null;
		}
	}