	int getMaxParallelism(int globalMaxParallelism) {
		return operatorMaxParallelism.orElse(globalMaxParallelism);
	}