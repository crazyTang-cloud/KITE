	public void run() throws Exception
	{
		final KeyGroupedIterator it = 
				new KeyGroupedIterator(closeableInput.getIterator(), keyPositions, keyClasses);
		
		while(this.running && it.nextKey()) {
			// cross all value of a certain key
			crossValues(it.getValues(), output);
		}
		
	}