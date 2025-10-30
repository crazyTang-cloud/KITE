    public void addMappingShouldThrowWhenMappingAlreadyExists() throws Exception {
        String user = "test";
        Domain domain = Domain.LOCALHOST;
        String address = "test@localhost2";

        expectedException.expect(RecipientRewriteTableException.class);

        virtualUserTable.addAddressMapping(user, domain, address);
        virtualUserTable.addAddressMapping(user, domain, address);
    }