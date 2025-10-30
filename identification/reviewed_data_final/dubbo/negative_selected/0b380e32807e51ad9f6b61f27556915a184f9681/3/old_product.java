    public void setName(String name) {
        checkName(Constants.NAME, name);
        this.name = name;
        if (StringUtils.isEmpty(id)) {
            id = name;
        }
    }