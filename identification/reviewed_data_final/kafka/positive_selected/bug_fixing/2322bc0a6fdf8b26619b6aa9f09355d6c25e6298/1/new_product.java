    public boolean assign() {
        assignActive();
        assignStandby(numStandbyReplicas);
        return false;
    }