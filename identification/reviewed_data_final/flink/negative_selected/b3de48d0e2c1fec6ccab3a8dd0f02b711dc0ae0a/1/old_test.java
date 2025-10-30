	public void testPatternCanHaveQuantifierSpecifiedOnce3() throws Exception {

		Pattern.begin("start").where(new SimpleCondition<Object>() {
			private static final long serialVersionUID = 8093713196099078214L;

			@Override
			public boolean filter(Object value) throws Exception {
				return true;
			}
		}).times(1).oneOrMore();
	}