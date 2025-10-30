	public void testCreateSingleTaskManager() {
		try {
			LocalInstanceManager li = new LocalInstanceManager(1);
			try {
	
				TaskManager[] tms = li.getTaskManagers();
	
				assertEquals(1, tms.length);
				assertEquals(ExecutionMode.LOCAL, tms[0].getExecutionMode());
				assertTrue(tms[0].getConnectionInfo().address().isLoopbackAddress());
			}
			finally {
				li.shutdown();
				TaskManager[] tms = li.getTaskManagers();
				assertEquals(0, tms.length);
			}
		}
		catch (Exception e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
	}