	public void test() throws StructureException {
		String id = "1qvrC03";
		CathDomain domain = CathFactory.getCathDatabase().getDomainByCathId(id);
		assertEquals("1QVR.C_332-400,C_514-540", domain.toCanonical().getIdentifier());
	}