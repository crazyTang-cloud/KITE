    public static ValueWithUnit parse(String providedLongWithUnitString) throws Exception {
        if (providedLongWithUnitString.equalsIgnoreCase(UNKNOWN)) {
            return new ValueWithUnit(Unit.NoUnit, UNKNOWN_VALUE);
        }
        if (providedLongWithUnitString.equalsIgnoreCase(UNLIMITED)) {
            return new ValueWithUnit(Unit.NoUnit, UNLIMITED_VALUE);
        }
        char lastChar = providedLongWithUnitString.charAt(providedLongWithUnitString.length() - 1);
        Unit unit = getUnit(lastChar);
        String argWithoutUnit = removeLastCharIfNeeded(providedLongWithUnitString, unit);
        return new ValueWithUnit(unit, Long.parseLong(argWithoutUnit));
    }