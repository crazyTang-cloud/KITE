    public static Object readStaticField(final Class<?> cls, final String fieldName, final boolean forceAccess)
        throws IllegalAccessException {
        final Field field = getField(cls, fieldName, forceAccess);
        if (field == null) {
            throw new IllegalArgumentException("Cannot locate field " + fieldName + " on " + cls);
        }
        //already forced access above, don't repeat it here:
        return readStaticField(field, false);
    }