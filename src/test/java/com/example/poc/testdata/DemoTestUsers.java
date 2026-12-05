package com.example.poc.testdata;

public final class DemoTestUsers {
    private static final DemoTestUser VALID_USER = new DemoTestUser("demo.qa", "Demo-Only-Password-246");

    private DemoTestUsers() { }

    public static DemoTestUser validUser() {
        return VALID_USER;
    }
}
