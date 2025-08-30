	public void testGetReplacement() {
		//TODO should test a case with a longer/more complicated version tree
		assertEquals("4HHB",PDBStatus.getReplacement("1HHB",false));
		assertEquals("3HHB",PDBStatus.getReplacement("3HHB",false));
	}