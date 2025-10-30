    public void shouldNotAllowNullMapperOnFlatMap() throws Exception {
        testStream.flatMap(null);
    }