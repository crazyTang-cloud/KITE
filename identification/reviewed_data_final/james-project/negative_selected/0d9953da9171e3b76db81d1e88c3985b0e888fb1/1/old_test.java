    void buildShouldThrowWhenWorkingDirectoryMissing() {
        assertThatThrownBy(() -> CassandraRabbitMQJamesConfiguration.builder().build())
            .isInstanceOf(MissingArgumentException.class)
            .hasMessage("Server needs a working.directory env entry");
    }