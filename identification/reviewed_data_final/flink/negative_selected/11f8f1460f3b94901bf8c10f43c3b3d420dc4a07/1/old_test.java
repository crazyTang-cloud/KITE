	public void getContractShouldFailIfOnlyUnknownStub() {
		new OperatorWithUnknownStub().getContract(Schema.Default);
	}