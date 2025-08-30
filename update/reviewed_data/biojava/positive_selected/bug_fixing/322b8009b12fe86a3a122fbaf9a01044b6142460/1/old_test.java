	public void testHistone() throws StructureException, IOException {

		Structure s = StructureIO.getStructure("5B2I");
		SubunitClustererParameters params = new SubunitClustererParameters();

		List<Subunit> subunits = SubunitExtractor.extractSubunits(s, params);

		// We expect all 8 histone subunits to be returned
		assertEquals(subunits.size(), 8);
		assertEquals(subunits.get(0).size(), 99);
		assertEquals(subunits.get(1).size(), 82);
		assertEquals(subunits.get(2).size(), 106);
	}