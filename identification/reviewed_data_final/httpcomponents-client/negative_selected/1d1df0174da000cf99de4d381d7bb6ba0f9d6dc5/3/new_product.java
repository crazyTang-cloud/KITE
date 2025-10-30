    protected HttpResponse getReconstructedResponse() {

        InputStream combinedStream = getCombinedInputStream();

        return constructResponse(response, combinedStream);
    }