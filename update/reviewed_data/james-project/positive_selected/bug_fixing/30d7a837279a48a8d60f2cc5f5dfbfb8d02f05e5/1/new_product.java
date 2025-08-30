    public static MemoryUsersRepository withoutVirtualHosting(DomainList domainList) {
        return new MemoryUsersRepository(domainList, false);
    }