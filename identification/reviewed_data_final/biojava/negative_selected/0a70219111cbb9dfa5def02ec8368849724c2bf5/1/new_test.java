	public void testGetStatus() throws IOException {
		Assert.assertEquals(Status.REMOVED, PDBStatus.getStatus("1HHB"));
		Assert.assertEquals(Status.CURRENT, PDBStatus.getStatus("3HHB"));
		Assert.assertEquals(Status.CURRENT, PDBStatus.getStatus("4HHB"));
	}