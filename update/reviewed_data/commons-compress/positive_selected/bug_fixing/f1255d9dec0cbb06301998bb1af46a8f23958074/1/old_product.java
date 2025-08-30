    public String getDefaultName() {
        if (DEFAULT_FILE_NAME.equals(fileName) || fileName == null) {
            return null;
        }

        final int dotPos = fileName.lastIndexOf(".");
        if (dotPos > 0) { // if the file starts with a dot then this is not an extension
            return fileName.substring(0, dotPos);
        }
        return fileName + "~";
    }