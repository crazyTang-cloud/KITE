    public void can_extract_interface_type_from_bounds_on_terminal_typeVariable() {

        assertThat(
                        inferFrom(OwningClassWithDeclaredUpperBounds.AbstractInner.class)
                                .resolveGenericReturnType(
                                        firstNamedMethod(
                                                "generic",
                                                OwningClassWithDeclaredUpperBounds.AbstractInner
                                                        .class))
                                .rawExtraInterfaces())
                .containsExactly(Comparable.class, Cloneable.class);
        assertThat(
                        inferFrom(OwningClassWithDeclaredUpperBounds.AbstractInner.class)
                                .resolveGenericReturnType(
                                        firstNamedMethod(
                                                "generic",
                                                OwningClassWithDeclaredUpperBounds.AbstractInner
                                                        .class))
                                .extraInterfaces())
                .containsExactly(
                        parameterizedTypeOf(Comparable.class, null, String.class), Cloneable.class);

        assertThat(
                        inferFrom(OwningClassWithNoDeclaredUpperBounds.AbstractInner.class)
                                .resolveGenericReturnType(
                                        firstNamedMethod(
                                                "generic",
                                                OwningClassWithNoDeclaredUpperBounds.AbstractInner
                                                        .class))
                                .extraInterfaces())
                .isEmpty();
    }