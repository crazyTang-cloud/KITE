	public void testFieldIndex() throws Exception {
		Fields schema = new Fields("a1", "a2");
		StormTuple<Object> tuple = new StormTuple<Object>(Tuple.getTupleClass(1).newInstance(),
				schema);

		Assert.assertEquals(0, tuple.fieldIndex("a1"));
		Assert.assertEquals(1, tuple.fieldIndex("a2"));
	}