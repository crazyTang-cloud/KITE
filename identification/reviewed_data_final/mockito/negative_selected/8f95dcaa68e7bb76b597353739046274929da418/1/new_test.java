    public void should_fail_when_return_Value_is_set_for_void_method() {
        assertThatThrownBy(
                        () -> {
                            new Returns("one")
                                    .validateFor(
                                            new InvocationBuilder()
                                                    .method("voidMethod")
                                                    .toInvocation());
                        })
                .isInstanceOf(MockitoException.class)
                .hasMessageContaining(
                        "'voidMethod' is a *void method* and it *cannot* be stubbed with a *return value*!");
    }