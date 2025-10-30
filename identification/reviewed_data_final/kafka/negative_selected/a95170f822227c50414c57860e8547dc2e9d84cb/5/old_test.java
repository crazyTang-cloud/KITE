    public void shouldNotAllowNullJoinerOnLeftJoin() throws Exception {
        table.leftJoin(table, null);
    }