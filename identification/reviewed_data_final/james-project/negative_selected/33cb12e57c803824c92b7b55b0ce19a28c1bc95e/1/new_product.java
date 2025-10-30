    public boolean isLocalEmail(MailAddress mailAddress) {
        if (mailAddress != null) {
            if (!isLocalServer(Domain.of(mailAddress.getDomain()))) {
                return false;
            }
            try {
                return localusers.contains(localusers.getUser(mailAddress));
            } catch (UsersRepositoryException e) {
                LOGGER.error("Unable to access UsersRepository", e);
            }
        }
        return false;
    }