    public static final ParameterizedType parameterizeWithOwner(final Type owner, final Class<?> rawClass,
        final Map<TypeVariable<?>, Type> typeArgMappings) {
        Validate.notNull(rawClass, "raw class is null");
        Validate.notNull(typeArgMappings, "typeArgMappings is null");
        return parameterizeWithOwner(owner, rawClass,
            extractTypeArgumentsFrom(typeArgMappings, rawClass.getTypeParameters()));
    }