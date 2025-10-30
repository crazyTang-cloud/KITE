    public void bounce(Mail mail, Exception ex) {
        if (mail.getSender() == null) {
            logger.debug("Null Sender: no bounce will be generated for " + mail.getName());
        } else {
            if (configuration.getBounceProcessor() != null) {
                mail.setAttribute(DELIVERY_ERROR, messageComposer.getErrorMsg(ex));
                mail.setState(configuration.getBounceProcessor());
                try {
                    mailetContext.sendMail(mail);
                } catch (MessagingException e) {
                    logger.debug("Exception re-inserting failed mail: ", e);
                }
            } else {
                bounceWithMailetContext(mail, ex);
            }
        }
    }