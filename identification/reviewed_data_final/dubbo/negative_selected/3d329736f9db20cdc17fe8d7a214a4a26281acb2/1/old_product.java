    String getSignature(URL url, Invocation invocation, String secrectKey, String time) {
        boolean parameterEncrypt = url.getParameter(Constants.PARAMTER_SIGNATURE_ENABLE_KEY, false);
        String signature;
        String requestString = String.format(Constants.SIGNATURE_STRING_FORMAT,
                url.getColonSeparatedKey(), invocation.getMethodName(), secrectKey, time);
        if (parameterEncrypt) {
            signature = SignatureUtils.sign(invocation.getArguments(), requestString, secrectKey);
        } else {
            signature = SignatureUtils.sign(requestString, secrectKey);
        }
        return signature;
    }