	public void testNotNextCannotBeOneOrMore() throws Exception {
		Pattern.begin("start").where(dummyCondition()).notNext("not").where(dummyCondition()).oneOrMore();
	}