	public boolean stopWorker(ResourceID resourceID) {
		LOG.info("Stopping worker {}.", resourceID);

		try {

			if (workersInLaunch.containsKey(resourceID)) {
				// update persistent state of worker to Released
				MesosWorkerStore.Worker worker = workersInLaunch.remove(resourceID);
				worker = worker.releaseWorker();
				workerStore.putWorker(worker);
				workersBeingReturned.put(extractResourceID(worker.taskID()), worker);

				taskMonitor.tell(new TaskMonitor.TaskGoalStateUpdated(extractGoalState(worker)), selfActor);

				if (worker.hostname().isDefined()) {
					// tell the launch coordinator that the task is being unassigned from the host, for planning purposes
					launchCoordinator.tell(new LaunchCoordinator.Unassign(worker.taskID(), worker.hostname().get()), selfActor);
				}
			}
			else if (workersBeingReturned.containsKey(resourceID)) {
				LOG.info("Ignoring request to stop worker {} because it is already being stopped.", resourceID);
			}
			else {
				LOG.warn("Unrecognized worker {}.", resourceID);
			}
		}
		catch (Exception e) {
			onFatalError(new ResourceManagerException("Unable to release a worker.", e));
		}

		return true;
	}