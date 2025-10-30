	public void testDestroyAll() {
		try {
			NetworkBufferPool globalPool = new NetworkBufferPool(10, 128, MemoryType.HEAP);

			BufferPool fixedPool = globalPool.createBufferPool(2, true);
			BufferPool nonFixedPool = globalPool.createBufferPool(5, false);

			assertEquals(2, fixedPool.getNumberOfRequiredMemorySegments());
			assertEquals(5, nonFixedPool.getNumberOfRequiredMemorySegments());

			Buffer[] buffers = {
					fixedPool.requestBuffer(),
					fixedPool.requestBuffer(),

					nonFixedPool.requestBuffer(),
					nonFixedPool.requestBuffer(),
					nonFixedPool.requestBuffer(),
					nonFixedPool.requestBuffer(),
					nonFixedPool.requestBuffer(),
					nonFixedPool.requestBuffer(),
					nonFixedPool.requestBuffer(),
					nonFixedPool.requestBuffer()
			};

			for (Buffer b : buffers) {
				assertNotNull(b);
				assertNotNull(b.getMemorySegment());
			}

			assertNull(fixedPool.requestBuffer());
			assertNull(nonFixedPool.requestBuffer());

			// destroy all allocated ones
			globalPool.destroyAllBufferPools();

			// check the destroyed status
			assertFalse(globalPool.isDestroyed());
			assertTrue(fixedPool.isDestroyed());
			assertTrue(nonFixedPool.isDestroyed());

			assertEquals(0, globalPool.getNumberOfRegisteredBufferPools());

			// buffers are not yet recycled
			assertEquals(0, globalPool.getNumberOfAvailableMemorySegments());

			// the recycled buffers should go to the global pool
			for (Buffer b : buffers) {
				b.recycle();
			}
			assertEquals(globalPool.getTotalNumberOfMemorySegments(), globalPool.getNumberOfAvailableMemorySegments());

			// can request no more buffers
			try {
				fixedPool.requestBuffer();
				fail("Should fail with an IllegalStateException");
			}
			catch (IllegalStateException e) {
				// that's the way we like it, aha, aha
			}

			try {
				nonFixedPool.requestBuffer();
				fail("Should fail with an IllegalStateException");
			}
			catch (IllegalStateException e) {
				// stayin' alive
			}

			// can create a new pool now
			assertNotNull(globalPool.createBufferPool(10, false));
		}
		catch (Exception e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
	}