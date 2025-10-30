    public void service(Mail mail) throws MessagingException {
        if (debug) {
            log(String.format("Sending mail %s to %s", mail, processor));
        }
        mail.setState(processor);
        if (noticeText.isPresent()) {
            setNoticeInErrorMessage(mail);
        }
    }