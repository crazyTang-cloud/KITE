	public void getContractClassShouldReturnNullForStub() {
		final Class<?> result = ContractUtil.getContractClass(Function.class);
		assertEquals(null, result);
	}