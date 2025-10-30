	public void testSetInputsWithNull() {
		Operator fixture = new ElementaryOperator(new JsonStream[] {});
		List<? extends JsonStream> inputs = null;

		fixture.setInputs(inputs);
	}