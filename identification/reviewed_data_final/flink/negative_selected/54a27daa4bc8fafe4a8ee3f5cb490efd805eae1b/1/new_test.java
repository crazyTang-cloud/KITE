	public void getContractClassShouldReturnCoGroupForCoGroupStub() {
		final Class<?> result = OperatorUtil.getContractClass(CoGrouper.class);
		assertEquals(CoGroupOperatorBase.class, result);
	}