    public <T> T newInstance(Class<T> cls) {
        return withParams(cls, constructorArgs);
    }