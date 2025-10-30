    public void storeMail(MailAddress recipient, Mail mail) throws MessagingException {
        String username = computeUsername(recipient);

        String locatedFolder = locateFolder(username, mail);
        mailboxAppender.append(mail.getMessage(), username, locatedFolder);

        metric.increment();
        log.info("Local delivered mail " + mail.getName() + " successfully from " + DeliveryUtils.prettyPrint(mail.getSender())
            + " to " + DeliveryUtils.prettyPrint(recipient) + " in folder " + locatedFolder);
    }