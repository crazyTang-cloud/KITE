	public void shouldConcatenateObjects() {
		Assert.assertEquals(
			createValueNode("bla1blu2"),
			BuiltinFunctions.concat(new JsonNode[] {
				createValueNode("bla"),
				createValueNode(1),
				createValueNode("blu"),
				createValueNode(2), }));
	}