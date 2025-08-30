	public synchronized void requestInstance(JobID jobID, Configuration conf, InstanceType instanceType)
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
		final CloudInstance instance = anyFloatingInstanceAvailable(owner, awsAccessId, awsSecretKey, instanceType);
		if (instance != null) {
			jobToInstanceMapping.assignInstanceToJob(instance);
			this.instanceListener.resourceAllocated(jobID, instance.asAllocatedResource());
		} else {

			// If there is no floating instance available we have to allocate a new one from the cloud
			final String instanceID = allocateCloudInstance(awsAccessId, awsSecretKey, instanceType);

			// Add the instance ID to reversed instances, so the instance is not treated as floating when it arrives
			this.reservedInstances.put(instanceID, jobID);
		}
	}