	int getMaxParallelism(SavepointMetadata metadata) {
		return operatorMaxParallelism.orElse(metadata.maxParallelism());
	}