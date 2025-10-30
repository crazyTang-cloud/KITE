	public void testUnrequestedDoubleWithDefaultValue() {
		ParameterTool parameter = ParameterTool.fromArgs(new String[]{"-double", "8"});
		Assert.assertEquals(Sets.newHashSet("double"), parameter.getUnrequestedParameters());

		// test parameter access
		Assert.assertEquals(8.0, parameter.getDouble("double", 0.0), 0.00001);
		Assert.assertEquals(Collections.emptySet(), parameter.getUnrequestedParameters());

		// test repeated access
		Assert.assertEquals(8.0, parameter.getDouble("double", 0.0), 0.00001);
		Assert.assertEquals(Collections.emptySet(), parameter.getUnrequestedParameters());
	}