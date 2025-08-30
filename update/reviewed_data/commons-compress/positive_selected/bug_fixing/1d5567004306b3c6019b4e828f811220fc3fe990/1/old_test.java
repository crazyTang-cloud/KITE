    public void testName(){
        byte [] buff = new byte[20];
        StringBuffer sb1 = new StringBuffer("abcdefghijklmnopqrstuvwxyz");
        int off = TarUtils.getNameBytes(sb1, buff, 1, buff.length-1);
        assertEquals(off, 20);
        StringBuffer sb2 = TarUtils.parseName(buff, 1, 10);
        assertEquals(sb2.toString(),sb1.substring(0,10));
        sb2 = TarUtils.parseName(buff, 1, 19);
        assertEquals(sb2.toString(),sb1.substring(0,19));
        buff = new byte[30];
        off = TarUtils.getNameBytes(sb1, buff, 1, buff.length-1);
        assertEquals(off, 30);
        sb2 = TarUtils.parseName(buff, 1, buff.length-1);
        assertEquals(sb1.toString(), sb2.toString());
    }