    protected Collection<InternetAddress> replaceInternetAddresses(Mail mail, Collection<InternetAddress> list) throws MessagingException {
        ImmutableSet.Builder<InternetAddress> builder = ImmutableSet.builder();
        for (InternetAddress internetAddress : list) {
            MailAddress mailAddress = new MailAddress(internetAddress);
            if (!SpecialAddress.isSpecialAddress(mailAddress)) {
                builder.add(internetAddress);
                continue;
            }

            SpecialAddressKind specialAddressKind = SpecialAddressKind.forValue(mailAddress.getLocalPart());
            if (specialAddressKind == null) {
                builder.add(mailAddress.toInternetAddress());
                continue;
            }

            switch (specialAddressKind) {
            case SENDER:
                MailAddress sender = mail.getSender();
                if (sender != null) {
                    builder.add(sender.toInternetAddress());
                }
                break;
            case REVERSE_PATH:
                MailAddress reversePath = mail.getSender();
                if (reversePath != null) {
                    builder.add(reversePath.toInternetAddress());
                }
                break;
            case FROM:
                try {
                    InternetAddress[] fromArray = (InternetAddress[]) mail.getMessage().getFrom();
                    builder.addAll(allOrSender(mail, fromArray));
                } catch (MessagingException me) {
                    log("Unable to parse the \"FROM\" header in the original message; ignoring.");
                }
                break;
            case REPLY_TO:
                try {
                    InternetAddress[] replyToArray = (InternetAddress[]) mail.getMessage().getReplyTo();
                    builder.addAll(allOrSender(mail, replyToArray));
                } catch (MessagingException me) {
                    log("Unable to parse the \"REPLY_TO\" header in the original message; ignoring.");
                }
                break;
            case TO:
            case RECIPIENTS:
                builder.addAll(toHeaders(mail));
                break;
            case NULL:
            case UNALTERED:
                break;
            case DELETE:
                builder.add(internetAddress);
                break;
            }
        }
        return builder.build();
    }