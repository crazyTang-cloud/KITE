    public void assertValidShouldNotThrowWhenNoDomainPartAndNoVirtualHosting() {
        MemoryUsersRepository memoryUsersRepository = MemoryUsersRepository.withoutVirtualHosting(domainList);

        assertThatCode(() -> memoryUsersRepository.assertValid(Username.of("user")))
            .doesNotThrowAnyException();
    }