	public void requestInstance(final JobID jobID, Configuration conf, final InstanceRequestMap instanceRequestMap,
			final List<String> splitAffinityList) throws InstanceException {

		if (conf == null) {
			throw new InstanceException("No job configuration provided, unable to acquire credentials");
		}
		// TODO: maybe load default credentials from config?

		// First check, if all required configuration entries are available

		final String awsAccessId = conf.getString("job.cloud.awsaccessid", null);
		LOG.info("found AWS access ID from Job Conf: " + awsAccessId);
		if (awsAccessId == null) {
			throw new InstanceException("Unable to allocate cloud instance: Cannot find AWS access ID");
		}
		final String awsSecretKey = conf.getString("job.cloud.awssecretkey", null);
		if (awsSecretKey == null) {
			throw new InstanceException("Unable to allocate cloud instance: Cannot find AWS secret key");
		}

		final String sshKeyPair = conf.getString("job.cloud.sshkeypair", null);

		JobToInstancesMapping jobToInstanceMapping = null;

		// Check if there already exist a mapping for this job
		synchronized (this.jobToInstancesMap) {
			jobToInstanceMapping = this.jobToInstancesMap.get(jobID);

			// Create new mapping if it does not yet exist
			if (jobToInstanceMapping == null) {
				LOG.debug("Creating new mapping for job " + jobID);
				jobToInstanceMapping = new JobToInstancesMapping(awsAccessId, awsSecretKey);
				this.jobToInstancesMap.put(jobID, jobToInstanceMapping);
			}
		}

		// Map containing the instances that will actually be requested via the EC2 interface..
		final Map<InstanceType, Integer> instancesToBeRequested = new HashMap<InstanceType, Integer>();

		// First we check, if there are any floating instances available that we can use

		// Iterate over all instance types
		final Iterator<Map.Entry<InstanceType, Integer>> it = instanceRequestMap.getMaximumIterator();
		while (it.hasNext()) {
			final Map.Entry<InstanceType, Integer> entry = it.next();
			final InstanceType actualInstanceType = entry.getKey();
			final int neededinstancecount = entry.getValue();

			LOG.info("Request for " + neededinstancecount + " instances of type " + actualInstanceType.getIdentifier());

			// Now check, if floating instances of specific type are available...
			final LinkedList<CloudInstance> floatinginstances = anyFloatingInstanceAvailable(awsAccessId, awsSecretKey,
				actualInstanceType, neededinstancecount);

			// now we assign all found floating instances...
			final JobToInstancesMapping mapping = this.jobToInstancesMap.get(jobID);
			if (mapping == null) {
				LOG.error("Cannot find mapping for job ID " + jobID);
				return;
			}

			LOG.info("Found " + floatinginstances.size() + " suitable floating instances.");
			for (CloudInstance ci : floatinginstances) {
				mapping.assignInstanceToJob(ci);
				CloudInstanceNotifier notifier = new CloudInstanceNotifier(this.instanceListener, jobID, ci);
				notifier.start();
			}

			if (floatinginstances.size() < neededinstancecount) {
				// we (still?) need to request new instances.

				// Add instances that need to be requested to the map..
				final int instancerequestcount = neededinstancecount - floatinginstances.size();
				instancesToBeRequested.put(actualInstanceType, instancerequestcount);

			}

		}// End iterating over instance types

		// Now, we need to request the EC2 instances..

		final LinkedList<String> instanceIDs = allocateCloudInstance(conf, awsAccessId, awsSecretKey,
			instancesToBeRequested, sshKeyPair);

		for (String i : instanceIDs) {
			this.reservedInstances.put(i, jobID);

		}
	}