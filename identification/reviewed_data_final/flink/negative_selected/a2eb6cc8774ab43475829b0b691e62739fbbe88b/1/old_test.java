	public void testWithoutBarriers() throws IOException, InterruptedException {

		List<BufferOrEvent> input = new LinkedList<BufferOrEvent>();
		input.add(createBuffer(0));
		input.add(createBuffer(0));
		input.add(createBuffer(0));

		InputGate mockIG = new MockInputGate(1, input);
		AbstractReader mockAR = new MockReader(mockIG);

		BarrierBuffer bb = new BarrierBuffer(mockIG, mockAR);

		assertEquals(input.get(0), bb.getNextNonBlocked());
		assertEquals(input.get(1), bb.getNextNonBlocked());
		assertEquals(input.get(2), bb.getNextNonBlocked());

		bb.cleanup();
	}