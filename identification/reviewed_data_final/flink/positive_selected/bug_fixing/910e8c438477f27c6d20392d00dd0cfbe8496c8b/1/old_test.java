	public void testJavaMemory() {
		try {
			long fullHeap = EnvironmentInformation.getMaxJvmHeapMemory();
			long free = EnvironmentInformation.getSizeOfFreeHeapMemory();
			long freeWithGC = EnvironmentInformation.getSizeOfFreeHeapMemoryWithDefrag();
			
			assertTrue(fullHeap > 0);
			assertTrue(free >= 0);
			assertTrue(freeWithGC >= 0);
			
			// we cannot make these assumptions, because the test JVM may grow / shrink during the GC
			// assertTrue(free <= fullHeap);
			// assertTrue(freeWithGC <= fullHeap);
		}
		catch (Exception e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
	}