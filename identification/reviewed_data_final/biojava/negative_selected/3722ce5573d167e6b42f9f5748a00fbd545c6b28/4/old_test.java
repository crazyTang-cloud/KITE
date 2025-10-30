	public void testGetIndexInQueryForTargetAt() {
		assertEquals(global.getIndexInQueryForTargetAt(1), 2);
		assertEquals(global.getIndexInQueryForTargetAt(2), 4);
		assertEquals(global.getIndexInQueryForTargetAt(3), 4);
		assertEquals(local.getIndexInQueryForTargetAt(1), 2);
		assertEquals(local.getIndexInQueryForTargetAt(2), 4);
		assertEquals(local.getIndexInQueryForTargetAt(3), 4);
	}