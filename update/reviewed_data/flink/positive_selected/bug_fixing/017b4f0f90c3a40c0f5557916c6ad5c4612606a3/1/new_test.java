	public void testReleaseCancelsVertex() {
		try {
			Execution ev = mock(Execution.class);

			SimpleSlot slot = getSlot();
			assertTrue(slot.setExecutedVertex(ev));
			assertEquals(ev, slot.getExecutedVertex());

			slot.releaseSlot();
			slot.releaseSlot();
			slot.releaseSlot();

			verify(ev, times(1)).fail(Matchers.any(Throwable.class));
		}
		catch (Exception e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
	}