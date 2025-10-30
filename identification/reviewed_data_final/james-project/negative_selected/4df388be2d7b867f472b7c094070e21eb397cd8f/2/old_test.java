    public void shouldNotAllowNullFilterMappingUrl() {
        assertThatThrownBy(() -> Configuration.builder().filter(null)).isInstanceOf(NullPointerException.class);
    }