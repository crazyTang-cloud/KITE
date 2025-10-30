	public void testFromPdbIdsUrl() {
		List<RCSBLigands> ligands = RCSBLigandsFactory.getFromPdbIds("1w0p", "4hhb");
		assertEquals(4, ligands.get(0).getLigands().size());
		assertEquals("CA", ligands.get(0).getLigands().get(0).getId());
		assertEquals(2, ligands.get(1).getLigands().size());
		assertEquals("HEM", ligands.get(1).getLigands().get(0).getId());
		assertEquals("C34 H32 FE N4 O4", ligands.get(1).getLigands().get(0).getFormula());
		assertEquals("O4 P -3", ligands.get(1).getLigands().get(1).getFormula());
	}