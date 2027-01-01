package aut.controller;

import aut.service.*;

import java.util.List;

/** Stories 4-6. */
public class ListController {
    private final ListService lists;
    private final Session session;
    private final Console console;

    public ListController(ListService lists, Session session, Console console) {
        this.lists = lists;
        this.session = session;
        this.console = console;
    }

    public void create() {
        long id = lists.createList(session.userId(), console.read("List name: ")).getId();
        console.print("Created list #" + id);
    }

    public void viewAll() {
        List<ListSummary> all = lists.getLists(session.userId());
        if (all.isEmpty()) console.print("You have no lists.");
        for (ListSummary l : all)
            console.print("#" + l.id() + " | " + l.name() + " | remaining: " + l.remaining());
    }

    public void delete() {
        lists.deleteList(session.userId(), console.readId("List ID: "));
        console.print("List deleted.");
    }
}
