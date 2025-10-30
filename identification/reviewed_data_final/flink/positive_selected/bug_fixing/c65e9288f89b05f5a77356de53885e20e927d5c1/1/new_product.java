	public void instantiateInvokable() throws Exception {

		if (this.invokableClass == null) {
			LOG.fatal("InvokableClass is null");
			return;
		}

		try {
			this.invokable = this.invokableClass.newInstance();
		} catch (InstantiationException e) {
			LOG.error(e);
		} catch (IllegalAccessException e) {
			LOG.error(e);
		}

		this.invokable.setEnvironment(this);
		this.invokable.registerInputOutput();

		if (this.jobID == null) {
			LOG.warn("jobVertexID is null");
		}

		// Set the vertex ID for all the gates
		for (int i = 0; i < this.inputGates.size(); i++) {
			this.inputGates.get(i).setJobID(this.jobID);
		}

		for (int i = 0; i < this.outputGates.size(); i++) {
			this.outputGates.get(i).setJobID(this.jobID);
		}
	}