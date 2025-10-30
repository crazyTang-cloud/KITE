	public void testGetReplaces() {
		assertEquals(new ArrayList<String>(), Arrays.asList(new String[] {}));
		
		assertEquals(Arrays.asList("1HHB"),PDBStatus.getReplaces("4HHB",false));
		assertEquals(Arrays.asList("1HHB"),PDBStatus.getReplaces("3HHB",false));
		assertEquals(Arrays.asList(), PDBStatus.getReplaces("1HHB", false));
		assertEquals(Arrays.asList("1M50","1KSA"),PDBStatus.getReplaces("3ENI",false));
		assertEquals(Arrays.asList("1M50","1KSA"),PDBStatus.getReplaces("3ENI",true));
		assertEquals(Arrays.asList("3CAT"),PDBStatus.getReplaces("8CAT",false));
		assertEquals(Arrays.asList("3CAT","1CAT"),PDBStatus.getReplaces("8CAT",true));
		
	}