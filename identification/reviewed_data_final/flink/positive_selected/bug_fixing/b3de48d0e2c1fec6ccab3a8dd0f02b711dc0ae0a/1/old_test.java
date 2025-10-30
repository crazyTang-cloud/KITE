	public void testPatternCanHaveQuantifierSpecifiedOnce4() throws Exception {

		Pattern.begin("start").where(new SimpleCondition<Object>() {
			private static final long serialVersionUID = -2995187062849334113L;

			@Override
			public boolean filter(Object value) throws Exception {
				return true;
			}
		}).oneOrMore().oneOrMore(true);
	}