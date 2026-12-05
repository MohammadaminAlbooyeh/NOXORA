package com.noxora.example;

import java.util.List;

/** Sample Java class. */
public final class Main {
    private static final int PORT = 8080;

    @Override
    public String toString() {
        return "Main{port=" + PORT + "}";
    }

    public static void main(String[] args) {
        List<String> names = List.of("ada", "linus");
        for (String name : names) {
            System.out.printf("hello %s%n", name);
        }
    }
}
