	public void testCleanUp() {
		try {
			
			final int CLEANUP_INTERVAL = 2;
			
			// configure a short cleanup interval
			Configuration config = new Configuration();
			config.setInteger("instancemanager.cluster.cleanupinterval", CLEANUP_INTERVAL);
			GlobalConfiguration.includeConfiguration(config);
			
			ClusterManager cm = new ClusterManager();
			TestInstanceListener testInstanceListener = new TestInstanceListener();
			cm.setInstanceListener(testInstanceListener);
			
			
			int ipcPort = ConfigConstants.DEFAULT_TASK_MANAGER_IPC_PORT;
			int dataPort = ConfigConstants.DEFAULT_TASK_MANAGER_DATA_PORT;

			HardwareDescription hardwareDescription = HardwareDescriptionFactory.construct(2, 2L * 1024L * 1024L * 1024L,
																				2L * 1024L * 1024L * 1024L);

			String hostname = "192.168.198.1";
			InetAddress address = InetAddress.getByName("192.168.198.1");
			
			InstanceConnectionInfo ici1 = new InstanceConnectionInfo(address, hostname, null, ipcPort + 0, dataPort + 0);
			InstanceConnectionInfo ici2 = new InstanceConnectionInfo(address, hostname, null, ipcPort + 15, dataPort + 15);
			InstanceConnectionInfo ici3 = new InstanceConnectionInfo(address, hostname, null, ipcPort + 30, dataPort + 30);
			
			// register three instances
			cm.reportHeartBeat(ici1, hardwareDescription);
			cm.reportHeartBeat(ici2, hardwareDescription);
			cm.reportHeartBeat(ici3, hardwareDescription);
			
			
			Map<InstanceType, InstanceTypeDescription> instanceTypeDescriptions = cm.getMapOfAvailableInstanceTypes();
			assertEquals(1, instanceTypeDescriptions.size());
			
			InstanceTypeDescription descr = instanceTypeDescriptions.entrySet().iterator().next().getValue();
			assertEquals(3, descr.getMaximumNumberOfAvailableInstances());
			
			// request some instances
			JobID jobID = new JobID();
			Configuration conf = new Configuration();

			InstanceRequestMap instancem = new InstanceRequestMap();
			instancem.setNumberOfInstances(cm.getDefaultInstanceType(), 1);
			cm.requestInstance(jobID, conf, instancem, null);
			
			ClusterManagerTestUtils.waitForInstances(jobID, testInstanceListener, 1, 1000);
			assertEquals(1, testInstanceListener.getNumberOfAllocatedResourcesForJob(jobID));
			
			// wait for the cleanup to kick in
			Thread.sleep(2000 * CLEANUP_INTERVAL);
			
			// check that the instances are gone
			ClusterManagerTestUtils.waitForInstances(jobID, testInstanceListener, 0, 1000);
			assertEquals(0, testInstanceListener.getNumberOfAllocatedResourcesForJob(jobID));
			
			
			instanceTypeDescriptions = cm.getMapOfAvailableInstanceTypes();
			assertEquals(1, instanceTypeDescriptions.size());
			
			descr = instanceTypeDescriptions.entrySet().iterator().next().getValue();
			assertEquals(0, descr.getMaximumNumberOfAvailableInstances());
			
			cm.shutdown();
		}
		catch (Exception e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
			Assert.fail("Test erroneous: " + e.getMessage());
		}
	}