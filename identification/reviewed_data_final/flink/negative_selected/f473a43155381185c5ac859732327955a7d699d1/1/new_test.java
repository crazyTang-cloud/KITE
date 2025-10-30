	public void testExactlyRanking() {
		final Ranking<String> ranking = new Ranking<String>(3);
		Assert.assertNull(ranking.insert("a", 1));
		Assert.assertNull(ranking.insert("b", 2));
		Assert.assertNull(ranking.insert("c", 0));
		final String[] expected = { "c", "a", "b" };
		Assert.assertArrayEquals(expected, ranking.toArray());
	}