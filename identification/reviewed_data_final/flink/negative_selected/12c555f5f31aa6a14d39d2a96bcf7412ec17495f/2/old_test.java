	public void testEscapeHTML() {
		String testString = "\b \t / \n \f \r <default>";
		String controlString = StringUtils.escapeHtml(testString);
		assertEquals("\\b \\t \\/ <br> \\f \\r &lt;default&gt;", controlString);
	}