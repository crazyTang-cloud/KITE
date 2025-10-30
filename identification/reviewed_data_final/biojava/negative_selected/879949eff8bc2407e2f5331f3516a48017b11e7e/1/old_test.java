	public void testFromPdbId() {
		RCSBLigands description = RCSBLigandsFactory.getFromPdbId(openStream("describeMol/4hhb_ligands.xml"));
		
		assertEquals("4HHB", description.getPdbId());
		List<RCSBLigand> ligands = description.getLigands();
		assertEquals(2, ligands.size());
		
		RCSBLigand ligand;
		
		ligand = ligands.get(0);
		assertEquals("HEM", ligand.getId());
		assertEquals("non-polymer", ligand.getType());
		assertEquals(616.487, ligand.getWeight(), 0.0);
		assertEquals("PROTOPORPHYRIN IX CONTAINING FE", ligand.getName());
		assertEquals("C34 H32 FE N4 O4", ligand.getFormula());
		assertEquals("FEDYMSUPMFCVOD-UJJXFSCMSA-N", ligand.getInChIKey());
		assertEquals("InChI=1S/C34H34N4O4/c1-7-21-17(3)25-13-26-19(5)23(9-11-33(39)40)31(37-26)16-32-24(10-12-34(41)42)20(6)28(38-32)15-30-22(8-2)18(4)27(36-30)14-29(21)35-25/h7-8,13-16,36-37H,1-2,9-12H2,3-6H3,(H,39,40)(H,41,42)/b25-13-,26-13-,27-14-,28-15-,29-14-,30-15-,31-16-,32-16-", ligand.getInChI());
		assertEquals("Cc1c2/cc/3\\nc(/cc\\4/c(c(/c(/[nH]4)c/c5n/c(c\\c(c1CCC(=O)O)[nH]2)/C(=C5C)CCC(=O)O)C=C)C)C(=C3C)C=C", ligand.getSmiles());

		ligand = ligands.get(1);
		assertEquals("PO4", ligand.getId());
		assertEquals("non-polymer", ligand.getType());
		assertEquals(94.971, ligand.getWeight(), 0.0);
		assertEquals("PHOSPHATE ION", ligand.getName());
		assertEquals("O4 P -3", ligand.getFormula());
		assertEquals("NBIIXXVUZAFLBC-UHFFFAOYSA-K", ligand.getInChIKey());
		assertEquals("InChI=1S/H3O4P/c1-5(2,3)4/h(H3,1,2,3,4)/p-3", ligand.getInChI());
		assertEquals("[O-]P(=O)([O-])[O-]", ligand.getSmiles());
	}