    public SchemaState computeSchemaState() {
        int version = computeVersion();
        if (version < minVersion) {
            return TOO_OLD;
        } else if (version < maxVersion) {
            return UPGRADABLE;
        } else if (version == maxVersion) {
            return UP_TO_DATE;
        } else {
            return TOO_RECENT;
        }
    }