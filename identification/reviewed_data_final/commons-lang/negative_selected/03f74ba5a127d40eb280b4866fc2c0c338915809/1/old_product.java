    public static String toFullyQualifiedPath(final Package context, final String resourceName) {
        Validate.notNull(context, "context" );
        Validate.notNull(resourceName, "resourceName");
        return context.getName().replace('.', '/') + "/" + resourceName;
    }