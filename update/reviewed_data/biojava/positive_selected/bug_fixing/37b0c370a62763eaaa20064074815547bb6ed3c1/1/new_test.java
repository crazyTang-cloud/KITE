	public void testGetReplacement() {
		assertFalse(Arrays.asList("YES").equals(Arrays.asList("NO"))); //check for deep equals
		
		// 1CMW is replacedBy NONE
		assertEquals(Arrays.asList(),PDBStatus.getReplacement("1CMW", true, false));
		assertEquals(Arrays.asList("1CMW"),PDBStatus.getReplacement("1CMW", true, true));
		
		// 1HHB is replacedBy 2-4HHB
		assertEquals(Arrays.asList("3HHB"),PDBStatus.getReplacement("3HHB",false,false));
		assertEquals(Arrays.asList("3HHB"),PDBStatus.getReplacement("3HHB",false,true));
		assertEquals(Arrays.asList("4HHB","3HHB","2HHB"),PDBStatus.getReplacement("1HHB",false,false));
		assertEquals(Arrays.asList("4HHB","3HHB","2HHB","1HHB"),PDBStatus.getReplacement("1HHB",false,true));
		
		// 1CAT is replacedBy 3CAT is replacedBy 7-8CAT
		assertEquals(Arrays.asList("8CAT","7CAT","3CAT","1CAT"),PDBStatus.getReplacement("1CAT",true,true));
		assertEquals(Arrays.asList("8CAT","7CAT"),PDBStatus.getReplacement("1CAT",true,false));
		assertEquals(Arrays.asList("8CAT","7CAT","3CAT"),PDBStatus.getReplacement("3CAT",true,true));
		assertEquals(Arrays.asList("8CAT","7CAT"),PDBStatus.getReplacement("3CAT",true,false));
	}