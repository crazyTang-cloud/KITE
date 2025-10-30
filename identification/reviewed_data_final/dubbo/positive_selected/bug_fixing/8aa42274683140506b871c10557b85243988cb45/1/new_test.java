    public void testTelnet() throws RemotingException {

        Channel channel = Mockito.mock(Channel.class);
        Map<String, String> param = new HashMap<>();
        param.put("telnet", "status");
        URL url = new URL("p1", "127.0.0.1", 12345, "path1", param);
        Mockito.when(channel.getUrl()).thenReturn(url);
        TelnetHandlerAdapter telnetHandlerAdapter = new TelnetHandlerAdapter();

        String message = "--no-prompt status ";
        String expectedResult = "OK\r\n";
        Assertions.assertEquals(expectedResult, telnetHandlerAdapter.telnet(channel, message));

        message = "--no-prompt status test";
        expectedResult = "Unsupported parameter test for status.\r\n";
        Assertions.assertEquals(expectedResult, telnetHandlerAdapter.telnet(channel, message));

        message = "--no-prompt test";
        expectedResult = "Unsupported command: test\r\n";
        Assertions.assertEquals(expectedResult, telnetHandlerAdapter.telnet(channel, message));

        message = "--no-prompt help";
        expectedResult = "Command: help disabled for security reasons, please enable support by listing the commands through 'telnet'\r\n";
        Assertions.assertEquals(expectedResult, telnetHandlerAdapter.telnet(channel, message));

        message = "--no-prompt";
        expectedResult = StringUtils.EMPTY_STRING;
        Assertions.assertEquals(expectedResult, telnetHandlerAdapter.telnet(channel, message));

        message = "help";
        expectedResult = "Command: help disabled for security reasons, please enable support by listing the commands through 'telnet'\r\ndubbo>";
        Assertions.assertEquals(expectedResult, telnetHandlerAdapter.telnet(channel, message));
    }