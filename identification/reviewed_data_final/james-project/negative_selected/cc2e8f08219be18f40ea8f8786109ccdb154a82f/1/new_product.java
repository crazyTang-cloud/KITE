    public static Optional<Role> from(String name) {
        Optional<Role> predefinedRole = predefinedRole(name);
        if (predefinedRole.isPresent()) {
            return predefinedRole;
        } else {
            return tryBuildCustomRole(name);
        }
    }