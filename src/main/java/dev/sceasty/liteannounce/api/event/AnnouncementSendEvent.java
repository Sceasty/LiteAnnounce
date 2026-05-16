package dev.sceasty.liteannounce.api.event;

import dev.sceasty.liteannounce.announcement.Announcement;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.Collection;

public final class AnnouncementSendEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Announcement announcement;
    private final Collection<? extends Player> recipients;
    private boolean cancelled;

    public AnnouncementSendEvent(Announcement announcement, Collection<? extends Player> recipients) {
        this.announcement = announcement;
        this.recipients = recipients;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public Announcement getAnnouncement() {
        return announcement;
    }

    public Collection<? extends Player> getRecipients() {
        return recipients;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
