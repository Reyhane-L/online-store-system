package com.onlinestore.service;

import java.util.List;

/** Read-side interface for notifications queued for display by the CLI. */
public interface NotificationFeed {

    /** Returns the notifications waiting to be displayed. */
    List<Notification> getSent();

    /** Removes notifications after they have been displayed. */
    void clear();
}
