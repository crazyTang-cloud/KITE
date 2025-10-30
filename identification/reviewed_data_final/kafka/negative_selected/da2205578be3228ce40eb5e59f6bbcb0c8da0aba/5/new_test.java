    public void shouldNotAllowNullMapperOnSelectKey() throws Exception {
        testStream.selectKey(null);
    }