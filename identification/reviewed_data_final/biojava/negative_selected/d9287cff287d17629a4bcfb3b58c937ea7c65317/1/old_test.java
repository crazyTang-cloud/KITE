	public void testParseAndEqualWithLengths() throws IOException, StructureException {

		AtomPositionMap map;

		String pdbId1 = "2eke";
		map = AtomPositionMap.ofAminoAcids(cache.getAtoms(pdbId1)); // TODO this could probably be mocked
		String string1 = "C_1023-1063,C_1064-1084";
		List<ResidueRange> list1 = ResidueRange.parseMultiple(string1, map);
		assertEquals(
				new ResidueRange("C", new ResidueNumber("C", 1023, null), new ResidueNumber("C", 1063, null), null),
				list1.get(0));
		assertEquals(
				new ResidueRange("C", new ResidueNumber("C", 1064, null), new ResidueNumber("C", 1084, null), null),
				list1.get(1));
		assertEquals(1063 - 1023, list1.get(0).getLength().intValue()); // no insertion codes
		assertEquals(1084 - 1064, list1.get(1).getLength().intValue());

		list1 = ResidueRange.parseMultiple(string1, map);
		assertEquals(
				new ResidueRange("C", new ResidueNumber("C", 1023, null), new ResidueNumber("C", 1063, null), null),
				list1.get(0));
		assertEquals(
				new ResidueRange("C", new ResidueNumber("C", 1064, null), new ResidueNumber("C", 1084, null), null),
				list1.get(1));

	}