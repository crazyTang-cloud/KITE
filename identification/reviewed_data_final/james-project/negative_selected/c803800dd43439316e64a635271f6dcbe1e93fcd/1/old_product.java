    public void service(Mail mail) throws MailetException {
        if (mail.getAttribute(attribute) == null) {
            return;
        }
        Map<String, byte[]> content = getAttributeContent(mail);
        try {
            sendContent(content);
        } catch (IOException e) {
            LOGGER.error("IOException while writing to AMQP: " + e.getMessage(), e);
        } catch (TimeoutException e) {
            LOGGER.error("TimeoutException while writing to AMQP: " + e.getMessage(), e);
        }
    }