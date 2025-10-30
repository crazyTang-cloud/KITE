    public void addMappingShouldThrowWhenMappingAlreadyExists() throws Exception {
        String user = "test";
        Domain domain = Domain.LOCALHOST;
        String address = "test@localhost2";
        MappingSource source = MappingSource.fromUser(user, domain);

        expectedException.expect(RecipientRewriteTableException.class);

        virtualUserTable.addAddressMapping(source, address);
        virtualUserTable.addAddressMapping(source, address);
    }