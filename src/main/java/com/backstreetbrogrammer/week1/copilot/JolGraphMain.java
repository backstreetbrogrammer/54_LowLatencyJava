package com.backstreetbrogrammer.week1.copilot;

import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.info.GraphLayout;

import java.util.ArrayList;
import java.util.List;

public class JolGraphMain {

    static class Node {
        Node left;
        Node right;
        int data;
    }

    public static void main(String[] args) {
        List<String> list = new ArrayList<>();

        list.add("A");
        list.add("B");

        System.out.println(
                GraphLayout.parseInstance(list)
                           .toFootprint());

        String str = "Hello JVM";
        System.out.println(
                GraphLayout.parseInstance(str)
                           .toPrintable());

        Node node = new Node();
        System.out.println(GraphLayout.parseInstance(node)
                                     // .toPrintable());
                                      .toFootprint());
    }
}
