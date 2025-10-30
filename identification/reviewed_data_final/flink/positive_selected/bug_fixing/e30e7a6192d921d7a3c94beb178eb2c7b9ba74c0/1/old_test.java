	public void getMapForNull() {
		MetricFetcher fetcher = new MetricFetcher(mock(ActorSystem.class), mock(JobManagerRetriever.class), mock(ExecutionContext.class));
		MetricStore store = fetcher.getMetricStore();

		TaskManagerMetricsHandler handler = new TaskManagerMetricsHandler(fetcher);

		Map<String, String> pathParams = new HashMap<>();

		Map<String, Object> metrics = handler.getMapFor(pathParams, store);

		assertNull(metrics);
	}