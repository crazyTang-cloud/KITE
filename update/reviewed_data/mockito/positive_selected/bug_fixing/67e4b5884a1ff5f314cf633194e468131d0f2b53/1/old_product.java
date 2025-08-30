    public <T> Class<? extends T> createMockType(Class<T> mockedType, Set<Class<?>> interfaces, SerializableMode serializableMode) {
        return defaultByteBuddyMockMaker.createMockType(mockedType, interfaces, serializableMode);
    }