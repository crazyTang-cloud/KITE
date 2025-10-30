	public void testLooksLikeRange() {
		String[] yes = new String[] {"A_", "A:", "ABC:", "abc:", "A_5-100", "A_5-100S", "A_5S-100", "A_5S-100S", "A_-5-100", "A_-5--100", "A_-5S--100S", "ABC:-5--200S"};
		for (String s : yes) {
			assertTrue(s + " was not considered a valid range format", ResidueRange.looksLikeRange(s));
		}
		String[] no = new String[] {"A", "A1", "A_1", "A_1-", "A_1S-", "A_1-100-", "A_-10-1000_", "", "3A:1-100"};
		for (String s : no) {
			assertFalse(s + " was considered a valid range format", ResidueRange.looksLikeRange(s));
		}
	}