    void buildShouldReturnConfigurationWithClassPathConfigurationPathWhenSpecified() {
        Configuration configuration = CassandraRabbitMQJamesConfiguration.builder()
            .workingDirectory("/path")
            .configurationFromClasspath()
            .build();

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(configuration.directories().getRootDirectory()).isEqualTo("/path");
            softly.assertThat(configuration.configurationPath().asString()).isEqualTo("classpath:");
        });
    }