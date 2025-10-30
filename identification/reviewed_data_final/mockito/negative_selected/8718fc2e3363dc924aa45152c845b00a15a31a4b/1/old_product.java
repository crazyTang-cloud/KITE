    public static String describe() {
        String description =
                String.format(
                        "Java               : %s\n"
                                + "JVM vendor name    : %s\n"
                                + "JVM vendor version : %s\n"
                                + "JVM name           : %s\n"
                                + "JVM version        : %s\n"
                                + "JVM info           : %s\n"
                                + "OS name            : %s\n"
                                + "OS version         : %s\n",
                        JAVA_VERSION,
                        JVM_VENDOR,
                        JVM_VENDOR_VERSION,
                        JVM_NAME,
                        JVM_VERSION,
                        JVM_INFO,
                        OS_NAME,
                        OS_VERSION);
        if (isAndroid()) {
            description =
                    join(
                            "IMPORTANT INFORMATION FOR ANDROID USERS:",
                            "",
                            "The regular Byte Buddy mock makers cannot generate code on an Android VM!",
                            "To resolve this, please use the 'mockito-android' dependency for your application:",
                            "http://search.maven.org/#search%7Cga%7C1%7Ca%3A%22mockito-android%22%20g%3A%22org.mockito%22",
                            "",
                            description);
        }
        return description;
    }