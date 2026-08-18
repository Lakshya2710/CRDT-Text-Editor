package com.example.crdt.model;

import java.util.Objects;

/**
 * One character in the RGA sequence.
 *
 * id        - globally unique, format "counter@clientId" (e.g. "5@clientA")
 * originId  - id of the element that was immediately to the left of this one
 *             at the moment it was inserted, or null if inserted at the very
 *             start of the document. This is what makes concurrent inserts
 *             at "the same place" resolvable deterministically.
 * value     - the character itself
 * deleted   - tombstone flag; deleted elements are kept (not removed) so
 *             that ids referenced as origins by later concurrent inserts
 *             remain resolvable.
 *
 * Plain getters/setters here on purpose - no Lombok - so this compiles with
 * a stock JDK/Maven setup with zero annotation-processor configuration
 * required.
 */
public class CharElement {
    private String id;
    private String originId;
    private char value;
    private boolean deleted;

    public CharElement() {
    }

    public CharElement(String id, String originId, char value, boolean deleted) {
        this.id = id;
        this.originId = originId;
        this.value = value;
        this.deleted = deleted;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOriginId() {
        return originId;
    }

    public void setOriginId(String originId) {
        this.originId = originId;
    }

    public char getValue() {
        return value;
    }

    public void setValue(char value) {
        this.value = value;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * Deterministic total order over ids, used ONLY to break ties between
     * two elements that share the same originId (i.e. were both inserted
     * concurrently at the same position). This must produce the exact same
     * result on every replica, which is why it depends only on the id
     * string, never on arrival order or local state.
     *
     * Convention: higher counter sorts first; on a counter tie, lexically
     * greater clientId sorts first. Any consistent total order works here -
     * what matters is that every replica uses the identical rule.
     */
    public static int compareIds(String idA, String idB) {
        Parsed a = Parsed.of(idA);
        Parsed b = Parsed.of(idB);
        if (a.counter != b.counter) {
            return Long.compare(b.counter, a.counter);
        }
        return b.clientId.compareTo(a.clientId);
    }

    private record Parsed(long counter, String clientId) {
        static Parsed of(String raw) {
            if (raw == null) return new Parsed(-1, "");
            int at = raw.indexOf('@');
            if (at < 0) return new Parsed(-1, raw);
            long counter = Long.parseLong(raw.substring(0, at));
            String clientId = raw.substring(at + 1);
            return new Parsed(counter, clientId);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CharElement that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
