    public void validateType(Class<?> classToMock) {
        TypeMockability typeMockability = MockUtil.typeMockabilityOf(classToMock);
        if (!typeMockability.mockable()) {
            throw cannotMockClass(classToMock, typeMockability.nonMockableReason());
        }
    }