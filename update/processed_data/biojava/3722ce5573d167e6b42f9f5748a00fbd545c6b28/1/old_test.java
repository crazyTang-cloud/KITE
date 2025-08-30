	public void testGetPercentageOfIdentity() {
		assertEquals(global.getPercentageOfIdentity(), 0.4, 0.01);
		assertEquals(local.getPercentageOfIdentity(), 0.66, 0.01);
	}