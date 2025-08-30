    public void testAddProcessorWithNullParents() {
        builder.addProcessor("processor", new MockProcessorSupplier<>(), (String) null);
    }