    public void testToString() {

        try {
            MailAddress a = new MailAddress(new InternetAddress(GOOD_ADDRESS));
            Assert.assertTrue(a.toString() + " != " + GOOD_ADDRESS, a.toString().equals(GOOD_ADDRESS));
        } catch (AddressException e) {
            System.out.println("AddressException" + e.getMessage());
            Assert.assertTrue(e.getMessage(), false);
        }
    }