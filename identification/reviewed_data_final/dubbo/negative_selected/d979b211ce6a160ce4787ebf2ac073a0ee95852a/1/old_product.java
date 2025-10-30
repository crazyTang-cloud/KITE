    public boolean isMatch(String input) {
        if (getPath() != null) {
            return isCaseSensitive()
                ? getPath().equals(input)
                : getPath().equalsIgnoreCase(input);
        } else if (getPrefix() != null) {
            return isCaseSensitive()
                ? input.startsWith(getPrefix())
                : input.toLowerCase().startsWith(getPrefix());
        }
        return input.matches(getRegex());
    }