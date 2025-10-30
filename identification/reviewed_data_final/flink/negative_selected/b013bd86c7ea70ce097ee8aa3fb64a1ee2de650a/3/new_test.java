	public void testSetInputsWithNull() {
		final Operator fixture = new ElementaryOperator(new JsonStream[] {});
		final List<? extends JsonStream> inputs = null;

		fixture.setInputs(inputs);
	}