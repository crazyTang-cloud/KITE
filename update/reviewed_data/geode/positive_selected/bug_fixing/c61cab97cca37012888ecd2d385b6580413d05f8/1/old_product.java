  public int hashCode() {
    int result = (int) (logsSize ^ (logsSize >>> 32));
    result = 31 * result + (int) (diskAvailable ^ (diskAvailable >>> 32));
    result = 31 * result + (int) (diskSize ^ (diskSize >>> 32));
    return result;
  }