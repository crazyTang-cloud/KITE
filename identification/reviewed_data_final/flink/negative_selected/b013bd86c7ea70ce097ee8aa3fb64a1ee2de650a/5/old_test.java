	public void shouldCloneCorrectly() {
		Operator fixture = new OpImpl(0);

		Operator result = fixture.clone();

		assertNotNull(result);
		assertEquals(fixture, result);
		assertNotSame(fixture, result);
	}