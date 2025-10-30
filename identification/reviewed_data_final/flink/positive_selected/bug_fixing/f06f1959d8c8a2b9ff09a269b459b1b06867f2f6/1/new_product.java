	public synchronized void reportHeartBeat(InstanceConnectionInfo instanceConnectionInfo, HardwareDescription hardwareDescription) {

		// Check if heart beat belongs to a floating instance
		if (this.floatingInstances.containsKey(instanceConnectionInfo)) {
			final FloatingInstance floatingInstance = this.floatingInstances.get(instanceConnectionInfo);
			floatingInstance.updateLastReceivedHeartBeat();
			return;
		}

		// Check if heart beat belongs to an assigned instance
		CloudInstance instance = isAssignedInstance(instanceConnectionInfo);
		if (instance != null) {
			// If it's an assigned instance, just update the heart beat time stamp and leave
			instance.updateLastReceivedHeartBeat();
			return;
		}

		// Check if heart beat belongs to a reserved instance
		try {
			instance = isReservedInstance(instanceConnectionInfo);
		} catch (InstanceException e) {
			LOG.error(e);
		}
		if (instance != null) {
			JobID jobID = null;
			jobID = this.reservedInstances.get(instance.getInstanceID());
			if (jobID == null) {
				LOG.error("Cannot find job ID to instance ID " + instance.getInstanceID());
				return;
			}

			this.reservedInstances.remove(instance.getInstanceID());
			instance.updateLastReceivedHeartBeat();

			final JobToInstancesMapping mapping = this.jobToInstancesMap.get(jobID);
			if (mapping == null) {
				LOG.error("Cannot find mapping for job ID " + jobID);
				return;
			}
			mapping.assignInstanceToJob(instance);
			// Trigger notification that instance is available (outside synchronized section)
			this.instanceListener.resourceAllocated(jobID, instance.asAllocatedResource());
			return;
		}

	}