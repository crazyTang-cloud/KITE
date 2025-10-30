	public static ActorRef startMetricQueryService(
		ActorSystem actorSystem,
		ResourceID resourceID,
		long maximumFramesize) {

		String actorName = resourceID == null
			? METRIC_QUERY_SERVICE_NAME
			: METRIC_QUERY_SERVICE_NAME + "_" + resourceID.getResourceIdString();

		return actorSystem.actorOf(Props.create(MetricQueryService.class, maximumFramesize), actorName);
	}