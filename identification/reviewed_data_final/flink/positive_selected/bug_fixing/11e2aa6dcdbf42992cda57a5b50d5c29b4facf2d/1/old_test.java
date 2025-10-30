	public void testDestroyAll() {
		try {
			NetworkBufferPool globalPool = new NetworkBufferPool(8, 128, MemoryType.HEAP);

			BufferPool lbp = globalPool.createBufferPool(5);

			assertEquals(5, lbp.getNumberOfRequiredMemorySegments());

			Buffer[] buffers = {
					lbp.requestBuffer(),
					lbp.requestBuffer(),
					lbp.requestBuffer(),
					lbp.requestBuffer(),
					lbp.requestBuffer(),
					lbp.requestBuffer(),
					lbp.requestBuffer(),
					lbp.requestBuffer()
			};

			for (Buffer b : buffers) {
				assertNotNull(b);
				assertNotNull(b.getMemorySegment());
			}

			assertNull(lbp.requestBuffer());

			// destroy all allocated ones
			globalPool.destroyAllBufferPools();

			// check the destroyed status
			assertFalse(globalPool.isDestroyed());
			assertTrue(lbp.isDestroyed());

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
				lbp.requestBuffer();
				fail("Should fail with an IllegalStateException");
			}
			catch (IllegalStateException e) {
				// stayin' alive
			}

			// can create a new pool now
			assertNotNull(globalPool.createBufferPool(8));
		}
		catch (Exception e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
	}