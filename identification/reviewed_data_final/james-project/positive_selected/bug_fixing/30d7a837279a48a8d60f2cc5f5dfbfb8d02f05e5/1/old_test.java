    public void assertValidShouldNotThrowWhenNoDomainPartAndNoVirtualHosting() {
        MemoryUsersRepository memoryUsersRepository = MemoryUsersRepository.withoutVirtualHosting();

        assertThatCode(() -> memoryUsersRepository.assertValid(Username.of("user")))
            .doesNotThrowAnyException();
    }