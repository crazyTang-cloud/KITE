	public void testFromHeteroAtomIdsUrl() {
		List<RCSBLigand> ligands = RCSBLigandsFactory.getFromHeteroAtomIds("NAG", "EBW");
		assertEquals("Wrong number of ligands", 2, ligands.size());
		assertEquals("Wrong formula", "C8 H15 N O6", ligands.get(0).getFormula());
		assertEquals("Wrong formula", "C27 H38 N2 O 2", ligands.get(1).getFormula());
	}