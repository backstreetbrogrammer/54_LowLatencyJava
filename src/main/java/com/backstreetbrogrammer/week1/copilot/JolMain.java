package com.backstreetbrogrammer.week1.copilot;

import org.openjdk.jol.info.ClassLayout;

public class JolMain {

    static class User {
        int id;
        long salary;
        boolean active;
    }

    static class A {
        boolean a;
        long b;
        boolean c;
    }

    static class B {
        long b;
        boolean a;
        boolean c;
    }

    public static void main(String[] args) {
        User user = new User();
        System.out.println(ClassLayout.parseInstance(user)
                                      .toPrintable());

        System.out.println(ClassLayout.parseClass(A.class)
                                      .toPrintable());

        System.out.println(ClassLayout.parseClass(B.class)
                                      .toPrintable());

        int[] arr = new int[10];
        System.out.println(ClassLayout.parseInstance(arr)
                                      .toPrintable());
    }

}
