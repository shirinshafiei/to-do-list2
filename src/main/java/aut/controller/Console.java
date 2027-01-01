package aut.controller;

import java.util.Scanner;

/** Text input and output of the CLI. */
public class Console {
    private final Scanner in = new Scanner(System.in);

    public String readRaw(String prompt) { System.out.print(prompt); return in.nextLine(); }
    public String read(String prompt) { return readRaw(prompt).trim(); }
    public long readId(String prompt) { return Long.parseLong(read(prompt)); }
    public void print(String line) { System.out.println(line); }
}
