	public void run() throws Exception
	{
		final KeyGroupedIterator it = 
				new KeyGroupedIterator(closeableInput.getIterator(), keyPositions, keyClasses);
		
		while(this.running && it.nextKey()) {
			// cross all value of a certain key
			
			
			/*ValuesIterator valueIt = it.getValues();
			while (valueIt.hasNext())
			{
				PactRecord record = valueIt.next();
				int key = record.getField(0, PactInteger.class).getValue();
				int value = record.getField(1, PactInteger.class).getValue();
				
				System.out.println("Key: " + key + "\tValue: "+value);
			}*/
			System.out.println("Processing Key: " + it.getKeys()[0]);
			crossValues(it.getValues(), output);
		}
		
	}