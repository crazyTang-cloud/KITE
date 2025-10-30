    public void testToPDB_StringBuffer() {
//        System.out.println("toPDB");
        StringBuffer buf = new StringBuffer("");
        String expResult =  "SITE     1 AC1  6 ARG H 221A LYS H 224  HOH H 403  HOH H 460                    " + newline +
                            "SITE     2 AC1  6 HOH H 464  HOH H 497                                          "+ newline;
        bindingSite.toPDB(buf);
        String result = buf.toString();
//        System.out.println("Expected:");
//        System.out.println(expResult);
//        System.out.println("Got:");
//        System.out.println(result);
        assertEquals(expResult, result);
    }