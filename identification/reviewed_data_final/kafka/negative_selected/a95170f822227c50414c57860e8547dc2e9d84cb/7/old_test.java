    public void shouldNotAllowNullJoinerOnOuterJoin() throws Exception {
        table.outerJoin(table, null);
    }