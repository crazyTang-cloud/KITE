    public void shouldCaptureArguments() {
        //given
        Invocation i = new InvocationBuilder().toInvocation();
        final ObjectBox box = new ObjectBox();
        CapturesArgumentsFromInvocation c = new CapturesArgumentsFromInvocation() {
            public void captureArgumentsFrom(Invocation i) {
                box.put(i);
            }};
        
        //when
        InvocationMarker.markVerified(Arrays.asList(i), c);
        
        //then
        assertEquals(i, box.getObject());
    }