package com.example.crdt.model;

/**
 * One CRDT operation as sent over WebSocket / returned by the REST sync
 * endpoint. "type" is "INSERT" or "DELETE".
 *
 * Plain getters/setters - no Lombok - for the same reason as CharElement.
 */
public class Operation {
    private String type;
    private String docId;
    private CharElement element; // populated for INSERT
    private String targetId;     // populated for DELETE

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDocId() {
        return docId;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }

    public CharElement getElement() {
        return element;
    }

    public void setElement(CharElement element) {
        this.element = element;
    }

    public String getTargetId() {
        return targetId;
    }

    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }
}
