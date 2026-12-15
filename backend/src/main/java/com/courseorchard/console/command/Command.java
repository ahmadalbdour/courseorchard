package com.courseorchard.console.command;

/** Command: an action as an object, so it can be stored, undone and listed. */
public interface Command {

    String description();

    void execute();

    void undo();
}
