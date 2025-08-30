    public void shouldMarkInvocationsAsVerifiedInOrder() {
        //given
        InOrderContextImpl context = new InOrderContextImpl();
        InvocationMarker marker = new InvocationMarker();
        Invocation i = new InvocationBuilder().toInvocation();
        InvocationMatcher im = new InvocationBuilder().toInvocationMatcher();
        assertFalse(context.isVerified(i));
        assertFalse(i.isVerified());
        
        //when
        marker.markVerifiedInOrder(Arrays.asList(i), im, context);
        
        //then
        assertTrue(context.isVerified(i));
        assertTrue(i.isVerified());
    }