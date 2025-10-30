    public void testRevalidateCacheEntryEndToEnd() throws ProtocolException, IOException, InterruptedException {
        CacheConfig config = new CacheConfig();
        config.setAsynchronousWorkersMax(1);
        config.setAsynchronousWorkersCore(1);
        impl = new AsynchronousValidator(mockClient, config);
        
        EasyMock.expect(mockCacheEntry.hasVariants()).andReturn(false);
        EasyMock.expect(mockClient.revalidateCacheEntry(target, request, mockContext, mockCacheEntry)).andReturn(null);
        
        replayMocks();
        impl.revalidateCacheEntry(target, request, mockContext, mockCacheEntry);
        
        try {
            // shut down backend executor and make sure all finishes properly, 1 second should be sufficient
            ExecutorService implExecutor = impl.getExecutor();
            implExecutor.shutdown();
            implExecutor.awaitTermination(1, TimeUnit.SECONDS);
        } catch (InterruptedException ie) {
            
        } finally {
            verifyMocks();
            
            Assert.assertEquals(0, impl.getScheduledIdentifiers().size());
        }
    }