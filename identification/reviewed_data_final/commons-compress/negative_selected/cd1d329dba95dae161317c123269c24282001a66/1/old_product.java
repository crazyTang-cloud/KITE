    public Date getModifyJavaTime() {
        return modifyTime != null ? new Date(modifyTime.getValue() * 1000) : null;
    }