    public boolean isLocalEmail(MailAddress mailAddress) {
        if (mailAddress != null) {
            if (!isLocalServer(mailAddress.getDomain().toLowerCase(Locale.US))) {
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