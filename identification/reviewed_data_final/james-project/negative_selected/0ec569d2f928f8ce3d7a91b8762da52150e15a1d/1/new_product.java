    protected Collection<MailAddress> replaceMailAddresses(Mail mail, Collection<MailAddress> list) {
        ImmutableSet.Builder<MailAddress> builder = ImmutableSet.builder();
        for (MailAddress mailAddress : list) {
            if (!SpecialAddress.isSpecialAddress(mailAddress)) {
                builder.add(mailAddress);
                continue;
            }

            SpecialAddressKind specialAddressKind = SpecialAddressKind.forValue(mailAddress.getLocalPart());
            if (specialAddressKind == null) {
                builder.add(mailAddress);
                continue;
            }
            switch (specialAddressKind) {
            case SENDER:
            case FROM:
                MailAddress sender = mail.getSender();
                if (sender != null) {
                    builder.add(sender);
                }
                break;
            case REPLY_TO:
                addReplyToFromMail(builder, mail);
                break;
            case REVERSE_PATH:
                MailAddress reversePath = mail.getSender();
                if (reversePath != null) {
                    builder.add(reversePath);
                }
                break;
            case RECIPIENTS:
            case TO:
                builder.addAll(mail.getRecipients());
                break;
            case UNALTERED:
            case NULL:
                break;
            case DELETE:
                builder.add(mailAddress);
                break;
            }
        }
        return builder.build();
    }