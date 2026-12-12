package com.backstreetbrogrammer.week1.copilot;

public class IdentityHashCodeMain {

    public static void main(String[] args) {
        final Object obj = new Object();

        System.out.println(System.identityHashCode(obj));
    }

}
