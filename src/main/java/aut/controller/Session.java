package aut.controller;

import aut.model.User;

/** The signed-in user of this CLI run; null means guest. */
public class Session {
    private User user;

    public boolean isGuest() { return user == null; }
    public long userId() { return user.getId(); }
    public String username() { return user.getUsername(); }
    public void signIn(User signedIn) { user = signedIn; }
    public void signOut() { user = null; }
}
