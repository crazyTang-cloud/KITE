	    public void testNextUid() throws Exception {
	        System.out.println("Testing nextUid");
	        MessageUid result = uuidProvider.nextUid(null, mailboxUUID);
	        assertEquals("Next UID is 1", 1, result.asLong());
	        result = longProvider.nextUid(null, mailboxLong);
	        assertEquals("Next UID is 1", 1, result.asLong());
	    }