    public void shouldNotAllowNullServletMappingUrl() {
        assertThatThrownBy(() -> Configuration.builder().serve(null)).isInstanceOf(NullPointerException.class);
    }