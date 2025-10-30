	public void testNextKeyOnly() throws Exception
	{
		Assert.assertTrue("KeyGroupedIterator must have another key.", this.psi.nextKey());
		Assert.assertEquals("KeyGroupedIterator returned a wrong key.", 1, ((PactInteger) this.psi.getKeys()[0]).getValue());
		
		Assert.assertTrue("KeyGroupedIterator must have another key.", this.psi.nextKey());
		Assert.assertEquals("KeyGroupedIterator returned a wrong key.", 2, ((PactInteger) this.psi.getKeys()[0]).getValue());
		
		Assert.assertTrue("KeyGroupedIterator must have another key.", this.psi.nextKey());
		Assert.assertEquals("KeyGroupedIterator returned a wrong key.", 3, ((PactInteger) this.psi.getKeys()[0]).getValue());
		
		Assert.assertTrue("KeyGroupedIterator must have another key.", this.psi.nextKey());
		Assert.assertEquals("KeyGroupedIterator returned a wrong key.", 4, ((PactInteger) this.psi.getKeys()[0]).getValue());
		
		Assert.assertTrue("KeyGroupedIterator must have another key.", this.psi.nextKey());
		Assert.assertEquals("KeyGroupedIterator returned a wrong key.", 5, ((PactInteger) this.psi.getKeys()[0]).getValue());
		
		Assert.assertFalse("KeyGroupedIterator must not have another key.", this.psi.nextKey());
		Assert.assertNull("KeyGroupedIterator must not have another value.", this.psi.getValues());
		
		Assert.assertFalse("KeyGroupedIterator must not have another key.", this.psi.nextKey());
		Assert.assertFalse("KeyGroupedIterator must not have another key.", this.psi.nextKey());
	}