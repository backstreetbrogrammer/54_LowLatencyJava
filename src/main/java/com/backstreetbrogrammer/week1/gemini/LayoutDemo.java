package com.backstreetbrogrammer.week1.gemini;

import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.info.GraphLayout;

public class LayoutDemo {

    // Deliberately awkward declaration order to observe JVM field grouping
    static class AwkwardOrder {
        boolean flag;   // 1 byte
        long bigId;     // 8 bytes
        byte tag;       // 1 byte
        int count;      // 4 bytes
        String label;   // 4 bytes (compressed oop) or 8 bytes
    }

    // Better declaration order matching size tiers
    static class GroupedOrder {
        long bigId;     // 8 bytes
        int count;      // 4 bytes
        String label;   // 4 bytes (compressed oop)
        boolean flag;   // 1 byte
        byte tag;       // 1 byte
    }

    public static void main(final String[] args) {
        final AwkwardOrder awkward = new AwkwardOrder();
        awkward.flag = true;
        awkward.bigId = 42L;
        awkward.tag = 7;
        awkward.count = 100;
        awkward.label = "sample";

        final GroupedOrder grouped = new GroupedOrder();
        grouped.bigId = 42L;
        grouped.count = 100;
        grouped.label = "sample";
        grouped.flag = true;
        grouped.tag = 7;

        System.out.println("=== AwkwardOrder Layout ===");
        System.out.println(ClassLayout.parseInstance(awkward).toPrintable());

        System.out.println("=== GroupedOrder Layout ===");
        System.out.println(ClassLayout.parseInstance(grouped).toPrintable());

        System.out.println("=== Object Graph Footprint (including referenced objects) ===");
        System.out.println(GraphLayout.parseInstance(awkward).toFootprint());
    }
}