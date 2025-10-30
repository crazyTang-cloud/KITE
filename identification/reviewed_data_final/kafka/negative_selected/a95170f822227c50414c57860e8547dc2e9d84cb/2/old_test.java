    public void shouldNotAllowNullJoinerJoin() throws Exception {
        table.join(table, null);
    }