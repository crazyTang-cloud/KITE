	public void testConvertJobGraphToExecutionGraph2() {

		File inputFile = null;
		JobID jobID = null;

		try {
			inputFile = ServerTestUtils.createInputFile(0);

			// create job graph
			final JobGraph jg = new JobGraph("Job Graph 1");
			jobID = jg.getJobID();

			// input vertex
			final JobFileInputVertex i1 = new JobFileInputVertex("Input 1", jg);
			i1.setFileInputClass(FileLineReader.class);
			i1.setFilePath(new Path("file://" + inputFile.getAbsolutePath()));

			// task vertex
			final JobTaskVertex t1 = new JobTaskVertex("Task 1", jg);
			t1.setTaskClass(ForwardTask1Input1Output.class);

			// output vertex
			final JobFileOutputVertex o1 = new JobFileOutputVertex("Output 1", jg);
			o1.setFileOutputClass(FileLineWriter.class);
			o1.setFilePath(new Path("file://" + ServerTestUtils.getRandomFilename()));

			// connect vertices
			i1.connectTo(t1, ChannelType.INMEMORY, CompressionLevel.NO_COMPRESSION);
			t1.connectTo(o1, ChannelType.INMEMORY, CompressionLevel.NO_COMPRESSION);

			LibraryCacheManager.register(jobID, new String[0]);

			// now convert job graph to execution graph
			final ExecutionGraph eg = new ExecutionGraph(jg, INSTANCE_MANAGER);

			// test instance types in ExecutionGraph
			final InstanceRequestMap instanceRequestMap = new InstanceRequestMap();
			final ExecutionStage executionStage = eg.getCurrentExecutionStage();
			executionStage.collectRequiredInstanceTypes(instanceRequestMap, ExecutionState.CREATED);
			assertEquals(1, instanceRequestMap.size());
			assertEquals(1,
				(int) instanceRequestMap.getMaximumNumberOfInstances(INSTANCE_MANAGER.getDefaultInstanceType()));

			// stage0
			ExecutionStage es = eg.getStage(0);
			ExecutionGroupVertex egv0 = null; // input1
			ExecutionGroupVertex egv1 = null; // output1
			ExecutionGroupVertex egv2 = null; // task1
			if (es.getStageMember(0).getName().equals("Input 1")) {
				egv0 = es.getStageMember(0);
			} else if (es.getStageMember(0).getName().equals("Output 1")) {
				egv1 = es.getStageMember(0);
			} else {
				egv2 = es.getStageMember(0);
			}
			if (es.getStageMember(1).getName().equals("Input 1")) {
				egv0 = es.getStageMember(1);
			} else if (es.getStageMember(1).getName().equals("Output 1")) {
				egv1 = es.getStageMember(1);
			} else {
				egv2 = es.getStageMember(1);
			}
			if (es.getStageMember(2).getName().equals("Input 1")) {
				egv0 = es.getStageMember(2);
			} else if (es.getStageMember(2).getName().equals("Output 1")) {
				egv1 = es.getStageMember(2);
			} else {
				egv2 = es.getStageMember(2);
			}
			ExecutionVertex ev0 = egv0.getGroupMember(0); // input1
			ExecutionVertex ev1 = egv1.getGroupMember(0); // output1
			ExecutionVertex ev2 = egv2.getGroupMember(0); // task1
			// ev0 (input1)
			assertEquals(INSTANCE_MANAGER.getDefaultInstanceType(), ev0.getAllocatedResource().getInstance().getType());
			// ev1 (output1)
			assertEquals(INSTANCE_MANAGER.getDefaultInstanceType(), ev1.getAllocatedResource().getInstance().getType());
			// ev2 (task1)
			assertEquals(INSTANCE_MANAGER.getDefaultInstanceType(), ev2.getAllocatedResource().getInstance().getType());
			assertEquals(ev0.getAllocatedResource(), ev1.getAllocatedResource());
			assertEquals(ev0.getAllocatedResource(), ev2.getAllocatedResource());
		} catch (GraphConversionException e) {
			fail(e.getMessage());
		} catch (IOException e) {
			fail(e.getMessage());
		} catch (JobGraphDefinitionException e) {
			fail(e.getMessage());
		} finally {
			if (inputFile != null) {
				inputFile.delete();
			}
			if (jobID != null) {
				try {
					LibraryCacheManager.unregister(jobID);
				} catch (IOException e) {
				}
			}
		}
	}