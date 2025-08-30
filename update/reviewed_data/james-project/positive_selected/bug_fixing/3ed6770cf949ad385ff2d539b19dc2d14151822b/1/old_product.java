    public List<InternetAddress> replaceInternetAddresses(Mail mailWithReplacementAddresses, List<InternetAddress> internetAddresses) throws MessagingException {
        ImmutableList.Builder<InternetAddress> builder = ImmutableList.builder();
        for (InternetAddress internetAddress : internetAddresses) {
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
                MailAddress sender = mailWithReplacementAddresses.getSender();
                if (sender != null) {
                    builder.add(sender.toInternetAddress());
                }
                break;
            case REVERSE_PATH:
                MailAddress reversePath = mailWithReplacementAddresses.getSender();
                if (reversePath != null) {
                    builder.add(reversePath.toInternetAddress());
                }
                break;
            case FROM:
                try {
                    InternetAddress[] fromArray = (InternetAddress[]) mailWithReplacementAddresses.getMessage().getFrom();
                    builder.addAll(allOrSender(mailWithReplacementAddresses, fromArray));
                } catch (MessagingException me) {
                    genericMailet.log("Unable to parse the \"FROM\" header in the original message; ignoring.");
                }
                break;
            case REPLY_TO:
                try {
                    InternetAddress[] replyToArray = (InternetAddress[]) mailWithReplacementAddresses.getMessage().getReplyTo();
                    builder.addAll(allOrSender(mailWithReplacementAddresses, replyToArray));
                } catch (MessagingException me) {
                    genericMailet.log("Unable to parse the \"REPLY_TO\" header in the original message; ignoring.");
                }
                break;
            case TO:
            case RECIPIENTS:
                builder.addAll(toHeaders(mailWithReplacementAddresses));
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