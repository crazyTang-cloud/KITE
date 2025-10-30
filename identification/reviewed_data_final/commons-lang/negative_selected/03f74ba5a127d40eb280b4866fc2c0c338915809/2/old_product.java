    public static String toFullyQualifiedName(final Package context, final String resourceName) {
        Validate.notNull(context, "context" );
        Validate.notNull(resourceName, "resourceName");
        return context.getName() + "." + resourceName;
    }