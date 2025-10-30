    public void testCallBackendMakesBackEndRequestAndHandlesResponse() throws Exception {
        mockImplMethods(GET_CURRENT_DATE, HANDLE_BACKEND_RESPONSE);
        getCurrentDateReturns(requestDate);
        backendCallWasMadeWithRequest(mockRequest);
        getCurrentDateReturns(responseDate);
        handleBackendResponseReturnsResponse(mockRequest, mockBackendResponse);

        replayMocks();

        impl.callBackend(host, mockRequest, mockContext);

        verifyMocks();
    }