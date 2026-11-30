package dungeonforge.items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/** Protection proxy that controls access to a chest's contents. */
public final class LockedChest implements Item {

    private final Chest subject;
    private final String lockId;
    private boolean locked = true;

    public LockedChest(Chest subject, String lockId) {
        if (subject == null) {
            throw new IllegalArgumentException("A lock needs something to guard");
        }
        this.subject = subject;
        this.lockId = lockId;
    }

    public boolean isLocked() {
        return locked;
    }

    public boolean unlock(Key key) {
        if (key != null && lockId.equals(key.opens())) {
            locked = false;
        }
        return !locked;
    }

    @Override
    public String getName() {
        return subject.getName();
    }

    @Override
    public double getWeight() {
        return subject.getWeight();
    }

    @Override
    public int getValue() {
        return locked ? 0 : subject.getValue();
    }

    @Override
    public Iterator<Item> children() {
        return locked
                ? Collections.emptyIterator()
                : subject.children();
    }

    @Override
    public String describe() {
        if (!locked) {
            return subject.describe();
        }
        return subject.getName() + " (locked, "
                + String.format("%.1f", getWeight()) + "kg)";
    }

    /** Captures a restore action without exposing the protected chest. */
    public Runnable memento() {
        boolean wasLocked = locked;
        List<Item> held = new ArrayList<>(subject.getContents());

        return () -> {
            locked = wasLocked;
            subject.getContents().clear();
            subject.getContents().addAll(held);
        };
    }
}