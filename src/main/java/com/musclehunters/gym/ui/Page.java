package com.musclehunters.gym.ui;

/** A screen shown in the main window's card layout. */
public interface Page {

    /** Called every time the page is opened so it can reload its data. */
    void onShow();
}
