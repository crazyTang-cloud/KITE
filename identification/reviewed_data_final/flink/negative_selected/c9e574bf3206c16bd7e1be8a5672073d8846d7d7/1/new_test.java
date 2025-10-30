	public void testNotNextCannotBeTimes() throws Exception {
		Pattern.begin("start").where(dummyCondition()).notNext("not").where(dummyCondition()).times(3);
	}