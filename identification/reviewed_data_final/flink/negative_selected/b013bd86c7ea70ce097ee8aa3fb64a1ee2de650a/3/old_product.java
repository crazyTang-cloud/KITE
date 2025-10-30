	public void setInputs(List<? extends JsonStream> inputs) {
		if (inputs == null)
			throw new NullPointerException("inputs must not be null");

		this.inputs.clear();
		for (JsonStream input : inputs)
			this.inputs.add(input == null ? null : input.getSource());
	}