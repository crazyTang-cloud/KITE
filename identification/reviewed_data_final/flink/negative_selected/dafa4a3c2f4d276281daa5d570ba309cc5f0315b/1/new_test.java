	public void testLog2Computation()
	{
		assertEquals(0, HashJoin.log2floor(1));
		assertEquals(1, HashJoin.log2floor(2));
		assertEquals(1, HashJoin.log2floor(3));
		assertEquals(2, HashJoin.log2floor(4));
		assertEquals(2, HashJoin.log2floor(5));
		assertEquals(2, HashJoin.log2floor(7));
		assertEquals(3, HashJoin.log2floor(8));
		assertEquals(3, HashJoin.log2floor(9));
		assertEquals(4, HashJoin.log2floor(16));
		assertEquals(4, HashJoin.log2floor(17));
		assertEquals(13, HashJoin.log2floor((0x1 << 13) + 1));
		assertEquals(30, HashJoin.log2floor(Integer.MAX_VALUE));
		assertEquals(31, HashJoin.log2floor(-1));
		
		try {
			HashJoin.log2floor(0);
			fail();
		}
		catch (ArithmeticException aex) {}
	}