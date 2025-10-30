    public Future<?> deleteAllMatchingQuery(QueryBuilder queryBuilder) {
        return deleteByQueryPerformer.perform(queryBuilder);
    }