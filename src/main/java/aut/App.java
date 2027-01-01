package aut;

import aut.service.AppService;
import aut.ui.ConsoleUI;

public class App {
    public static void main(String[] args) {
        new ConsoleUI(new AppService()).run();
    }
}
