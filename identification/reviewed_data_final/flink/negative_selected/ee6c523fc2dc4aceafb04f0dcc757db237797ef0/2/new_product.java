	public void releaseAllocatedResource(JobID jobID, Configuration conf,
			AllocatedResource allocatedResource) throws InstanceException
	{
		synchronized (this.lock) {
			// release the instance from the host
			final ClusterInstance clusterInstance = (ClusterInstance) allocatedResource.getInstance();
			final AllocatedSlice removedSlice = clusterInstance.removeAllocatedSlice(allocatedResource.getAllocationID());

			// remove the local association between instance and job
			final List<AllocatedSlice> slicesOfJob = this.slicesOfJobs.get(jobID);
			if (slicesOfJob == null) {
				LOG.error("Cannot find allocated slice to release allocated slice for job " + jobID);
				return;
			}

			slicesOfJob.remove(removedSlice);

			// Clean up
			if (slicesOfJob.isEmpty()) {
				this.slicesOfJobs.remove(jobID);
			}

			// Check pending requests
			checkPendingRequests();
		}
	}