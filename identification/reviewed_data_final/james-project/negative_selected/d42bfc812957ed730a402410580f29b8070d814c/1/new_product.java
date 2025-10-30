    public void storeMail(MailAddress recipient, Mail mail) throws MessagingException {
        String username = computeUsername(recipient);

        String locatedFolder = locateFolder(username, mail);
        mailboxAppender.append(mail.getMessage(), username, locatedFolder);

        metric.increment();
        LOGGER.info("Local delivered mail {} successfully from {} to {} in folder {}", mail.getName(),
            DeliveryUtils.prettyPrint(mail.getSender()), DeliveryUtils.prettyPrint(recipient), locatedFolder);
    }