        private ConcurrentTestRunner build() {
            return new ConcurrentTestRunner(
                threadCount,
                operationCount.orElse(DEFAULT_OPERATION_COUNT),
                operation);
        }