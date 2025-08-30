	public static ActorRef startMetricQueryService(ActorSystem actorSystem) {
		return actorSystem.actorOf(Props.create(MetricQueryService.class), METRIC_QUERY_SERVICE_NAME);
	}