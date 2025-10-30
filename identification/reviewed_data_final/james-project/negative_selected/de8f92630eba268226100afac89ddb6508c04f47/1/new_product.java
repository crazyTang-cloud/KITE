    public void service(Mail mail) {
        try {
            MimeMessage message = mail.getMessage () ;

            message.setHeader(headerName, headerValue);
            message.saveChanges();
        } catch (javax.mail.MessagingException me) {
            log(me.getMessage());
        }
    }