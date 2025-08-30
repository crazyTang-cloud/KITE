	public void testSetArrayInputsWithNullElement() {
		final Operator<?> input1 = new OpImpl(0);
		final Operator<?> input2 = new OpImpl(1);
		final Operator<?> fixture = new OpImpl(0).withInputs(input1, input2);

		fixture.setInputs((Operator<?>) null);

		assertEquals(1, fixture.getInputs().size());
		assertEquals(Arrays.asList((Operator<?>) null), fixture.getInputs());
	}