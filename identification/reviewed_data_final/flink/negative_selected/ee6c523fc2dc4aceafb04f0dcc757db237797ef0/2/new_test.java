	public void testAllocationDeallocation() {
		try {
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
			
			// register three instances
			cm.reportHeartBeat(ici1, hardwareDescription);
			cm.reportHeartBeat(ici2, hardwareDescription);
			
			
			Map<InstanceType, InstanceTypeDescription> instanceTypeDescriptions = cm.getMapOfAvailableInstanceTypes();
			assertEquals(1, instanceTypeDescriptions.size());
			
			InstanceTypeDescription descr = instanceTypeDescriptions.entrySet().iterator().next().getValue();
			
			assertEquals(2, descr.getMaximumNumberOfAvailableInstances());
			
			
			// allocate something
			JobID jobID = new JobID();
			Configuration conf = new Configuration();
			InstanceRequestMap instanceRequestMap = new InstanceRequestMap();
			instanceRequestMap.setNumberOfInstances(cm.getDefaultInstanceType(), 2);
			cm.requestInstance(jobID, conf, instanceRequestMap, null);
			
			ClusterManagerTestUtils.waitForInstances(jobID, testInstanceListener, 3, 1000);
			
			List<AllocatedResource> allocatedResources = testInstanceListener.getAllocatedResourcesForJob(jobID);
			assertEquals(2, allocatedResources.size());
			
			Iterator<AllocatedResource> it = allocatedResources.iterator();
			Set<AllocationID> allocationIDs = new HashSet<AllocationID>();
			while (it.hasNext()) {
				AllocatedResource allocatedResource = it.next();
				if (ConfigConstants.DEFAULT_INSTANCE_TYPE.equals(allocatedResource.getInstance().getType().getIdentifier())) {
					fail("Allocated unexpected instance of type "
						+ allocatedResource.getInstance().getType().getIdentifier());
				}

				if (allocationIDs.contains(allocatedResource.getAllocationID())) {
					fail("Discovered allocation ID " + allocatedResource.getAllocationID() + " at least twice");
				} else {
					allocationIDs.add(allocatedResource.getAllocationID());
				}
			}

			// Try to allocate more resources which must result in an error
			try {
				InstanceRequestMap instancem = new InstanceRequestMap();
				instancem.setNumberOfInstances(cm.getDefaultInstanceType(), 1);
				cm.requestInstance(jobID, conf, instancem, null);

				fail("ClusterManager allowed to request more instances than actually available");

			} catch (InstanceException ie) {
				// Exception is expected and correct behavior here
			}

			// Release all allocated resources
			it = allocatedResources.iterator();
			while (it.hasNext()) {
				final AllocatedResource allocatedResource = it.next();
				cm.releaseAllocatedResource(jobID, conf, allocatedResource);
			}
			
			// Now further allocations should be possible
			
			InstanceRequestMap instancem = new InstanceRequestMap();
			instancem.setNumberOfInstances(cm.getDefaultInstanceType(), 1);
			cm.requestInstance(jobID, conf, instancem, null);
			
			
			cm.shutdown();
		}
		catch (Exception e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
			Assert.fail("Test erroneous: " + e.getMessage());
		}
	}