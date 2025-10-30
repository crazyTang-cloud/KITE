	public void testWorkerFailed() throws Exception {
		new Context() {{
			// set the initial persistent state with a launched worker
			MesosWorkerStore.Worker worker1launched = MesosWorkerStore.Worker.newWorker(task1).launchWorker(slave1, slave1host);
			when(rmServices.workerStore.getFrameworkID()).thenReturn(Option.apply(framework1));
			when(rmServices.workerStore.recoverWorkers()).thenReturn(singletonList(worker1launched));
			startResourceManager();

			// tell the RM that a task failed
			when(rmServices.workerStore.removeWorker(task1)).thenReturn(true);
			resourceManager.taskTerminated(new TaskMonitor.TaskTerminated(task1, Protos.TaskStatus.newBuilder()
				.setTaskId(task1).setSlaveId(slave1).setState(Protos.TaskState.TASK_FAILED).build()));

			// verify that the instance state was updated
			verify(rmServices.workerStore).removeWorker(task1);
			assertThat(resourceManager.workersInLaunch.entrySet(), empty());
			assertThat(resourceManager.workersBeingReturned.entrySet(), empty());

			// verify that `closeTaskManagerConnection` was called
			assertThat(resourceManager.closedTaskManagerConnections, hasItem(extractResourceID(task1)));
		}};
	}