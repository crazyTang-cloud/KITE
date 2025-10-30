	public void testShutdown() {
		try {
			InstanceManager cm = new InstanceManager();
			cm.shutdown();
			
			try {
				HardwareDescription resources = HardwareDescription.extractFromSystem(4096);
				InetAddress address = InetAddress.getByName("127.0.0.1");
				InstanceConnectionInfo ici = new InstanceConnectionInfo(address, 10000, 20000);
		
				cm.registerTaskManager(ici, resources, 1);
				fail("Should raise exception in shutdown state");
			}
			catch (IllegalStateException e) {
				// expected
			}
			
			try {
				cm.reportHeartBeat(new InstanceID());
				fail("Should raise exception in shutdown state");
			}
			catch (IllegalStateException e) {
				// expected
			}
		}
		catch (Exception e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
			Assert.fail("Test erroneous: " + e.getMessage());
		}
	}