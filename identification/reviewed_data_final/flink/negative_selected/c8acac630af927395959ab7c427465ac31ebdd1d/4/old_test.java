	public void shouldCreateRightCamelCaseRepresentation() {
		Assert.assertEquals(
			TextNode.valueOf("This Is Just A Test !!!"),
			BuiltinFunctions.camelCase(TextNode.valueOf("this iS JusT a TEST !!!")));
	}