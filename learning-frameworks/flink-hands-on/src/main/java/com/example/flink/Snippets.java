package com.example.flink;

import java.time.Duration;

import org.apache.flink.util.TimeUtils;

public class Snippets {
    public static void main(String[] args) {
        Duration d = TimeUtils.parseDuration("10 ms");
        System.out.println(d.getSeconds());
    }
}
