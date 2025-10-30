    public String getAuthority() {
        if (StringUtils.isEmpty(getUsername())
                && StringUtils.isEmpty(getPassword())) {
            return null;
        }
        return (getUsername() == null ? "" : getUsername())
                + ":" + (getPassword() == null ? "" : getPassword());
    }