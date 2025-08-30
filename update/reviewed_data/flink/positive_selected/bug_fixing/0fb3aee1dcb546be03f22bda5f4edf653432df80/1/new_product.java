	public synchronized void requestInstance(JobID jobID, Configuration conf, InstanceType instanceType, int count)
			throws InstanceException {

		if (conf == null) {
			throw new InstanceException("No job configuration provided, unable to acquire credentials");
		}

		// First check, if all required configuration entries are available
		final String owner = conf.getString("job.cloud.username", null);
		if (owner == null) {
			throw new InstanceException("Unable to allocate cloud instance: Cannot find username");
		}

		final String awsAccessId = conf.getString("job.cloud.awsaccessid", null);
		if (awsAccessId == null) {
			throw new InstanceException("Unable to allocate cloud instance: Cannot find AWS access ID");
		}

		final String awsSecretKey = conf.getString("job.cloud.awssecretkey", null);
		if (awsSecretKey == null) {
			throw new InstanceException("Unable to allocate cloud instance: Cannot find AWS secret key");
		}

		JobToInstancesMapping jobToInstanceMapping = null;

		// Check if there already exist a mapping for this job
		synchronized (this.jobToInstancesMap) {
			jobToInstanceMapping = this.jobToInstancesMap.get(jobID);

			// Create new mapping if it does not yet exist
			if (jobToInstanceMapping == null) {
				LOG.debug("Creating new mapping for job " + jobID);
				jobToInstanceMapping = new JobToInstancesMapping(owner, awsAccessId, awsSecretKey);
				this.jobToInstancesMap.put(jobID, jobToInstanceMapping);
			}
		}

		// Check if there is any floating instance with matching owner and type

		final LinkedList<CloudInstance> floatinginstances = anyFloatingInstanceAvailable(owner, awsAccessId,
			awsSecretKey, instanceType, count);

		if (floatinginstances.size() >= count) {
			// we have enough floating instances.. no need to request any new instances.

			for (CloudInstance ci : floatinginstances) {
				jobToInstanceMapping.assignInstanceToJob(ci);
				this.instanceListener.resourceAllocated(jobID, ci.asAllocatedResource());
			}

		} else {
			// we don't have enough floating instances..

			// first, use the floating instances we have:
			for (CloudInstance ci : floatinginstances) {
				jobToInstanceMapping.assignInstanceToJob(ci);
				this.instanceListener.resourceAllocated(jobID, ci.asAllocatedResource());
			}

			// now we still have to request new instances..
			int neededInstances = count - floatinginstances.size();

			LinkedList<String> instanceIDs = allocateCloudInstance(awsAccessId, awsSecretKey, instanceType,
				neededInstances);

			for (String i : instanceIDs) {
				this.reservedInstances.put(i, jobID);

			}

		}
	}