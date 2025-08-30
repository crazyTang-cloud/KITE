    public ClassicHttpRequest buildConditionalRequestFromVariants(final ClassicHttpRequest request,
                                                              final Map<String, Variant> variants) {
        final ClassicHttpRequest newRequest = ClassicRequestCopier.INSTANCE.copy(request);
        newRequest.setHeaders(request.getAllHeaders());

        // we do not support partial content so all etags are used
        final StringBuilder etags = new StringBuilder();
        boolean first = true;
        for(final String etag : variants.keySet()) {
            if (!first) {
                etags.append(",");
            }
            first = false;
            etags.append(etag);
        }

        newRequest.setHeader(HeaderConstants.IF_NONE_MATCH, etags.toString());
        return newRequest;
    }