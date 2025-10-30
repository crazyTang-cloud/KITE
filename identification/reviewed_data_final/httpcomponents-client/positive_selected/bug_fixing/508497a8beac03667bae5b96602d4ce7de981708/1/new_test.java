    public void testRevalidateCacheEntrySchedulesExecutionAndPopulatesIdentifier() {
        impl = new AsynchronousValidator(mockExecutor);

        EasyMock.expect(mockCacheEntry.hasVariants()).andReturn(false);
        mockExecutor.execute(EasyMock.isA(AsynchronousValidationRequest.class));

        replayMocks();
        impl.revalidateCacheEntry(mockClient, route, request, context, mockExecAware, mockCacheEntry);
        verifyMocks();

        Assert.assertEquals(1, impl.getScheduledIdentifiers().size());
    }