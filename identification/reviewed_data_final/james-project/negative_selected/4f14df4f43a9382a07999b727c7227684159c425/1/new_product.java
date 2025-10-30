    public HookResult doRcpt(SMTPSession session, MailAddress sender, MailAddress rcpt) {
        if ((session.getRcptCount() + 1) > maxRcpt) {
            LOGGER.info("Maximum recipients of " + maxRcpt + " reached");
            
            return MAX_RCPT;
        } else {
            return HookResult.declined();
        }
    }