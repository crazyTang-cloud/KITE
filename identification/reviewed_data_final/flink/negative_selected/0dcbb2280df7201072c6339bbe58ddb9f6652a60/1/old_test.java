	public void shouldReadProperInputs() throws IOException
	{
		when(inputMock.readBoolean()).thenReturn(true);
		when(inputMock.readInt()).thenReturn(10);
		
		
		String readString = StringRecord.readString(inputMock);
		assertThat(readString, is(not(nullValue())));
		
		
	}