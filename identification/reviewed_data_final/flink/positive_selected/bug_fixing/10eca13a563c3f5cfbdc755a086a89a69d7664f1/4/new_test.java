	public void shouldCloneCorrectly() {
		final Operator<?> fixture = new OpImpl(0);

		final Operator<?> result = fixture.clone();

		assertNotNull(result);
		assertEquals(fixture, result);
		assertNotSame(fixture, result);
	}