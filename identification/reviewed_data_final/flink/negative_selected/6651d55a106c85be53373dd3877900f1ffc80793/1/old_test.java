	public void shouldReadProperInputs() {
		try {

			when(this.inputMock.readBoolean()).thenReturn(true);
			when(this.inputMock.readInt()).thenReturn(10);

			final String readString = StringRecord.readString(inputMock);
			assertThat(readString, is(not(nullValue())));

		} catch (IOException ioe) {
			fail(ioe.getMessage());
		}

	}