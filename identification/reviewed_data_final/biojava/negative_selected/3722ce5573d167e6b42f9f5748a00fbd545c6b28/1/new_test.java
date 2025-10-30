	public void testGetIndexInTargetForQueryAt() {
		assertEquals(global.getIndexInTargetForQueryAt(1), 1);
		assertEquals(global.getIndexInTargetForQueryAt(2), 1);
		assertEquals(global.getIndexInTargetForQueryAt(3), 1);
		assertEquals(global.getIndexInTargetForQueryAt(4), 2);
		assertEquals(local.getIndexInTargetForQueryAt(1), 1);
		assertEquals(local.getIndexInTargetForQueryAt(2), 1);
		assertEquals(local.getIndexInTargetForQueryAt(3), 1);
		assertEquals(local.getIndexInTargetForQueryAt(4), 2);
	}