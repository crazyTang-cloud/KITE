	public void run() throws Exception
	{
		if (LOG.isDebugEnabled())
			LOG.debug(getLogString("Preprocessing done, iterator obtained."));

		// cache references on the stack
		final SpillingResettableMutableObjectIterator iter = this.tempIterator;
		final OutputCollector output = this.output;
		
		PactRecord record = new PactRecord();
		// run stub implementation
		while (this.running && iter.next(record))
		{
			// forward pair to output writer
			output.collect(record);
		}
			
	}