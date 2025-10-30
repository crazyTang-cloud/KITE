	private static OptimizedPlan getOptimizedPlan(Optimizer compiler, JobWithJars prog, int parallelism) throws CompilerException,
																					ProgramInvocationException {
		return getOptimizedPlan(compiler, prog.getPlan(), parallelism);
	}