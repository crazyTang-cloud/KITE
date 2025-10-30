    public HttpResponse getReconstructedResponse() throws IOException {

        InputStream combinedStream = getCombinedInputStream();

        return constructResponse(response, combinedStream);
    }