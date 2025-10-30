	public void testUnrequestedRequired() {
		ParameterTool parameter = ParameterTool.fromArgs(new String[]{"-required", "∞"});
		Assert.assertEquals(Sets.newHashSet("required"), parameter.getUnrequestedParameters());

		// test parameter access
		Assert.assertEquals("∞", parameter.getRequired("required"));
		Assert.assertEquals(Collections.emptySet(), parameter.getUnrequestedParameters());

		// test repeated access
		Assert.assertEquals("∞", parameter.getRequired("required"));
		Assert.assertEquals(Collections.emptySet(), parameter.getUnrequestedParameters());
	}