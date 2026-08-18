package com.example.crdt.crdt;

import com.example.crdt.model.CharElement;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A Replicated Growable Array (RGA) sequence CRDT for one document.
 *
 * Correctness assumption: this server is the single relay for every client
 * of a document (see EditorController) - all operations pass through
 * integrate() here in the order the server receives them, and every client
 * receives them in that same order over its WebSocket subscription. That
 * means an element's originId is always already present when a later
 * operation references it; this implementation does NOT handle
 * out-of-causal-order delivery (a fully decentralized / peer-to-peer CRDT
 * would need a buffer-and-retry step for that, which is out of scope here).
 *
 * Complexity note: integrate()/indexOfId() are O(n) per operation (linear
 * scan over the current sequence). Fine for a demo/interview-scale project;
 * a production implementation would use an indexed skip structure to avoid
 * the O(n) scan, which is a known, explicitly out-of-scope limitation here.
 */
public class RgaDocument {
    private final List<CharElement> elements = new ArrayList<>();
    private final Map<String, Boolean> knownIds = new ConcurrentHashMap<>();

    public synchronized void localInsert(CharElement newElem) {
        integrate(newElem);
    }

    public synchronized void localDelete(String targetId) {
        for (CharElement e : elements) {
            if (e.getId().equals(targetId)) {
                e.setDeleted(true);
                return;
            }
        }
    }

    private int indexOfId(String id) {
        if (id == null) return -1;
        for (int i = 0; i < elements.size(); i++) {
            if (elements.get(i).getId().equals(id)) return i;
        }
        return -1;
    }

    /**
     * Integrates a (possibly remote) insertion into the sequence.
     *
     * The tricky part: when two elements are inserted concurrently "at the
     * same place", they don't necessarily share the exact same originId -
     * one might be inserted after the OTHER (forming a small chain both
     * rooted at the same original origin). A naive implementation that only
     * compares direct originId equality stops too early and can converge to
     * different final text on different replicas depending on arrival
     * order. This version walks forward past the whole same-origin
     * "subtree" - including elements whose origin is itself a descendant
     * inserted after the incoming element's origin - which is what actually
     * guarantees convergence (this is the standard fix; see e.g. the YATA
     * algorithm used in Yjs, or Roh et al.'s original RGA paper).
     */
    public synchronized void integrate(CharElement incoming) {
        if (knownIds.putIfAbsent(incoming.getId(), Boolean.TRUE) != null) {
            return; // already applied - integration must be idempotent
        }

        int originIdx = indexOfId(incoming.getOriginId());
        int i = originIdx + 1;

        while (i < elements.size()) {
            CharElement o = elements.get(i);
            int oOriginIdx = indexOfId(o.getOriginId());

            if (oOriginIdx < originIdx) {
                // o's origin sits before incoming's origin -> o is not part
                // of incoming's subtree at all; incoming goes here.
                break;
            } else if (oOriginIdx == originIdx) {
                // Direct sibling: both inserted right after the same
                // origin. Deterministic id order decides who stays left.
                if (CharElement.compareIds(o.getId(), incoming.getId()) < 0) {
                    i++;
                } else {
                    break;
                }
            } else {
                // o's origin is itself something after incoming's origin,
                // i.e. o is a descendant deeper in the same subtree - it
                // must stay to the left of incoming.
                i++;
            }
        }

        elements.add(i, incoming);
    }

    public synchronized String getPlainText() {
        StringBuilder sb = new StringBuilder();
        for (CharElement e : elements) {
            if (!e.isDeleted()) sb.append(e.getValue());
        }
        return sb.toString();
    }

    /** Full ordered snapshot (including tombstones) for late-joining clients. */
    public synchronized List<CharElement> snapshot() {
        return new ArrayList<>(elements);
    }
}
