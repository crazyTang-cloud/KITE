	public void testValue() {
		final IntNode intnode = new IntNode(23);
		Assert.assertEquals(Integer.valueOf(23), intnode.getIntValue());
	}