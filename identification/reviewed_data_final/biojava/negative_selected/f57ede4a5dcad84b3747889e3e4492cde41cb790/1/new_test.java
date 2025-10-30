	public void testGetNumGaps() {
		assertEquals(global.getNumGaps(), 3);
		assertEquals(local.getNumGaps(), 2);
		assertEquals(local2.getNumGaps(), 0);
	}