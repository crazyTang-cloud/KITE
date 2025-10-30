    public void testRound() throws Exception {
        // tests for public static Date round(Date date, int field)
        assertEquals(dateParser.parse("January 1, 2002"),
                DateUtils.round(date1, Calendar.YEAR),
                "round year-1 failed");
        assertEquals(dateParser.parse("January 1, 2002"),
                DateUtils.round(date2, Calendar.YEAR),
                "round year-2 failed");
        assertEquals(dateParser.parse("February 1, 2002"),
                DateUtils.round(date1, Calendar.MONTH),
                "round month-1 failed");
        assertEquals(dateParser.parse("December 1, 2001"),
                DateUtils.round(date2, Calendar.MONTH),
                "round month-2 failed");
        assertEquals(dateParser.parse("February 1, 2002"),
                DateUtils.round(date0, DateUtils.SEMI_MONTH),
                "round semimonth-0 failed");
        assertEquals(dateParser.parse("February 16, 2002"),
                DateUtils.round(date1, DateUtils.SEMI_MONTH),
                "round semimonth-1 failed");
        assertEquals(dateParser.parse("November 16, 2001"),
                DateUtils.round(date2, DateUtils.SEMI_MONTH),
                "round semimonth-2 failed");


        assertEquals(dateParser.parse("February 13, 2002"),
                DateUtils.round(date1, Calendar.DATE),
                "round date-1 failed");
        assertEquals(dateParser.parse("November 18, 2001"),
                DateUtils.round(date2, Calendar.DATE),
                "round date-2 failed");
        assertEquals(dateTimeParser.parse("February 12, 2002 13:00:00.000"),
                DateUtils.round(date1, Calendar.HOUR),
                "round hour-1 failed");
        assertEquals(dateTimeParser.parse("November 18, 2001 1:00:00.000"),
                DateUtils.round(date2, Calendar.HOUR),
                "round hour-2 failed");
        assertEquals(dateTimeParser.parse("February 12, 2002 12:35:00.000"),
                DateUtils.round(date1, Calendar.MINUTE),
                "round minute-1 failed");
        assertEquals(dateTimeParser.parse("November 18, 2001 1:23:00.000"),
                DateUtils.round(date2, Calendar.MINUTE),
                "round minute-2 failed");
        assertEquals(dateTimeParser.parse("February 12, 2002 12:34:57.000"),
                DateUtils.round(date1, Calendar.SECOND),
                "round second-1 failed");
        assertEquals(dateTimeParser.parse("November 18, 2001 1:23:11.000"),
                DateUtils.round(date2, Calendar.SECOND),
                "round second-2 failed");
        assertEquals(dateTimeParser.parse("February 3, 2002 00:00:00.000"),
                DateUtils.round(dateAmPm1, Calendar.AM_PM),
                "round ampm-1 failed");
        assertEquals(dateTimeParser.parse("February 3, 2002 12:00:00.000"),
                DateUtils.round(dateAmPm2, Calendar.AM_PM),
                "round ampm-2 failed");
        assertEquals(dateTimeParser.parse("February 3, 2002 12:00:00.000"),
                DateUtils.round(dateAmPm3, Calendar.AM_PM),
                "round ampm-3 failed");
        assertEquals(dateTimeParser.parse("February 4, 2002 00:00:00.000"),
                DateUtils.round(dateAmPm4, Calendar.AM_PM),
                "round ampm-4 failed");

        // tests for public static Date round(Object date, int field)
        assertEquals(dateParser.parse("January 1, 2002"),
                DateUtils.round((Object) date1, Calendar.YEAR),
                "round year-1 failed");
        assertEquals(dateParser.parse("January 1, 2002"),
                DateUtils.round((Object) date2, Calendar.YEAR),
                "round year-2 failed");
        assertEquals(dateParser.parse("February 1, 2002"),
                DateUtils.round((Object) date1, Calendar.MONTH),
                "round month-1 failed");
        assertEquals(dateParser.parse("December 1, 2001"),
                DateUtils.round((Object) date2, Calendar.MONTH),
                "round month-2 failed");
        assertEquals(dateParser.parse("February 16, 2002"),
                DateUtils.round((Object) date1, DateUtils.SEMI_MONTH),
                "round semimonth-1 failed");
        assertEquals(dateParser.parse("November 16, 2001"),
                DateUtils.round((Object) date2, DateUtils.SEMI_MONTH),
                "round semimonth-2 failed");
        assertEquals(dateParser.parse("February 13, 2002"),
                DateUtils.round((Object) date1, Calendar.DATE),
                "round date-1 failed");
        assertEquals(dateParser.parse("November 18, 2001"),
                DateUtils.round((Object) date2, Calendar.DATE),
                "round date-2 failed");
        assertEquals(dateTimeParser.parse("February 12, 2002 13:00:00.000"),
                DateUtils.round((Object) date1, Calendar.HOUR),
                "round hour-1 failed");
        assertEquals(dateTimeParser.parse("November 18, 2001 1:00:00.000"),
                DateUtils.round((Object) date2, Calendar.HOUR),
                "round hour-2 failed");
        assertEquals(dateTimeParser.parse("February 12, 2002 12:35:00.000"),
                DateUtils.round((Object) date1, Calendar.MINUTE),
                "round minute-1 failed");
        assertEquals(dateTimeParser.parse("November 18, 2001 1:23:00.000"),
                DateUtils.round((Object) date2, Calendar.MINUTE),
                "round minute-2 failed");
        assertEquals(dateTimeParser.parse("February 12, 2002 12:34:57.000"),
                DateUtils.round((Object) date1, Calendar.SECOND),
                "round second-1 failed");
        assertEquals(dateTimeParser.parse("November 18, 2001 1:23:11.000"),
                DateUtils.round((Object) date2, Calendar.SECOND),
                "round second-2 failed");
        assertEquals(dateTimeParser.parse("February 12, 2002 12:34:57.000"),
                DateUtils.round((Object) cal1, Calendar.SECOND),
                "round calendar second-1 failed");
        assertEquals(dateTimeParser.parse("November 18, 2001 1:23:11.000"),
                DateUtils.round((Object) cal2, Calendar.SECOND),
                "round calendar second-2 failed");
        assertEquals(dateTimeParser.parse("February 3, 2002 00:00:00.000"),
                DateUtils.round((Object) dateAmPm1, Calendar.AM_PM),
                "round ampm-1 failed");
        assertEquals(dateTimeParser.parse("February 3, 2002 12:00:00.000"),
                DateUtils.round((Object) dateAmPm2, Calendar.AM_PM),
                "round ampm-2 failed");
        assertEquals(dateTimeParser.parse("February 3, 2002 12:00:00.000"),
                DateUtils.round((Object) dateAmPm3, Calendar.AM_PM),
                "round ampm-3 failed");
        assertEquals(dateTimeParser.parse("February 4, 2002 00:00:00.000"),
                DateUtils.round((Object) dateAmPm4, Calendar.AM_PM),
                "round ampm-4 failed");

        assertThrows(NullPointerException.class, () -> DateUtils.round((Date) null, Calendar.SECOND));
        assertThrows(IllegalArgumentException.class, () -> DateUtils.round((Calendar) null, Calendar.SECOND));
        assertThrows(IllegalArgumentException.class, () -> DateUtils.round((Object) null, Calendar.SECOND));
        assertThrows(ClassCastException.class, () -> DateUtils.round("", Calendar.SECOND));
        assertThrows(IllegalArgumentException.class, () -> DateUtils.round(date1, -9999));

        assertEquals(dateTimeParser.parse("February 3, 2002 00:00:00.000"),
                DateUtils.round((Object) calAmPm1, Calendar.AM_PM),
                "round ampm-1 failed");
        assertEquals(dateTimeParser.parse("February 3, 2002 12:00:00.000"),
                DateUtils.round((Object) calAmPm2, Calendar.AM_PM),
                "round ampm-2 failed");
        assertEquals(dateTimeParser.parse("February 3, 2002 12:00:00.000"),
                DateUtils.round((Object) calAmPm3, Calendar.AM_PM),
                "round ampm-3 failed");
        assertEquals(dateTimeParser.parse("February 4, 2002 00:00:00.000"),
                DateUtils.round((Object) calAmPm4, Calendar.AM_PM),
                "round ampm-4 failed");

        // Fix for https://issues.apache.org/bugzilla/show_bug.cgi?id=25560 / LANG-13
        // Test rounding across the beginning of daylight saving time
        try {
            TimeZone.setDefault(zone);
            dateTimeParser.setTimeZone(zone);
            assertEquals(dateTimeParser.parse("March 30, 2003 00:00:00.000"),
                    DateUtils.round(date4, Calendar.DATE),
                    "round MET date across DST change-over");
            assertEquals(dateTimeParser.parse("March 30, 2003 00:00:00.000"),
                    DateUtils.round((Object) cal4, Calendar.DATE),
                    "round MET date across DST change-over");
            assertEquals(dateTimeParser.parse("March 30, 2003 00:00:00.000"),
                    DateUtils.round(date5, Calendar.DATE),
                    "round MET date across DST change-over");
            assertEquals(dateTimeParser.parse("March 30, 2003 00:00:00.000"),
                    DateUtils.round((Object) cal5, Calendar.DATE),
                    "round MET date across DST change-over");
            assertEquals(dateTimeParser.parse("March 30, 2003 00:00:00.000"),
                    DateUtils.round(date6, Calendar.DATE),
                    "round MET date across DST change-over");
            assertEquals(dateTimeParser.parse("March 30, 2003 00:00:00.000"),
                    DateUtils.round((Object) cal6, Calendar.DATE),
                    "round MET date across DST change-over");
            assertEquals(dateTimeParser.parse("March 30, 2003 00:00:00.000"),
                    DateUtils.round(date7, Calendar.DATE),
                    "round MET date across DST change-over");
            assertEquals(dateTimeParser.parse("March 30, 2003 00:00:00.000"),
                    DateUtils.round((Object) cal7, Calendar.DATE),
                    "round MET date across DST change-over");

            assertEquals(dateTimeParser.parse("March 30, 2003 01:00:00.000"),
                    DateUtils.round(date4, Calendar.HOUR_OF_DAY),
                    "round MET date across DST change-over");
            assertEquals(dateTimeParser.parse("March 30, 2003 01:00:00.000"),
                    DateUtils.round((Object) cal4, Calendar.HOUR_OF_DAY),
                    "round MET date across DST change-over");
            assertEquals(dateTimeParser.parse("March 30, 2003 03:00:00.000"),
                    DateUtils.round(date5, Calendar.HOUR_OF_DAY),
                    "round MET date across DST change-over");
            assertEquals(dateTimeParser.parse("March 30, 2003 03:00:00.000"),
                    DateUtils.round((Object) cal5, Calendar.HOUR_OF_DAY),
                    "round MET date across DST change-over");
            assertEquals(dateTimeParser.parse("March 30, 2003 03:00:00.000"),
                    DateUtils.round(date6, Calendar.HOUR_OF_DAY),
                    "round MET date across DST change-over");
            assertEquals(dateTimeParser.parse("March 30, 2003 03:00:00.000"),
                    DateUtils.round((Object) cal6, Calendar.HOUR_OF_DAY),
                    "round MET date across DST change-over");
            assertEquals(dateTimeParser.parse("March 30, 2003 04:00:00.000"),
                    DateUtils.round(date7, Calendar.HOUR_OF_DAY),
                    "round MET date across DST change-over");
            assertEquals(dateTimeParser.parse("March 30, 2003 04:00:00.000"),
                    DateUtils.round((Object) cal7, Calendar.HOUR_OF_DAY),
                    "round MET date across DST change-over");
        } finally {
            TimeZone.setDefault(defaultZone);
            dateTimeParser.setTimeZone(defaultZone);
        }
    }