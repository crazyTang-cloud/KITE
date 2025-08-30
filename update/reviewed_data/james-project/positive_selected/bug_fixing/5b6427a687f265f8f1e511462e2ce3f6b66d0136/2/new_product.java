    public void deleteAllMatchingQuery(QueryBuilder queryBuilder, RoutingKey routingKey) {
        deleteByQueryPerformer.perform(queryBuilder, routingKey).block();
    }