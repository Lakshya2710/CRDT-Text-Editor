package com.example.crdt.controller;

import com.example.crdt.crdt.RgaDocument;
import com.example.crdt.model.CharElement;
import com.example.crdt.model.Operation;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class EditorController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ConcurrentHashMap<String, RgaDocument> activeDocs = new ConcurrentHashMap<>();

    public EditorController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * REST sync endpoint: a client fetches this on load / reconnect to get
     * the document's current full state before subscribing to live updates.
     * Without this, a client that joins after edits have already happened
     * would start from an empty document and only see future operations.
     */
    @GetMapping("/api/document/{docId}")
    @ResponseBody
    public List<CharElement> getDocumentSnapshot(@PathVariable String docId) {
        RgaDocument doc = activeDocs.computeIfAbsent(docId, k -> new RgaDocument());
        return doc.snapshot();
    }

    @MessageMapping("/edit/{docId}")
    public void handleOperation(@DestinationVariable String docId, @Payload Operation operation) {
        RgaDocument doc = activeDocs.computeIfAbsent(docId, k -> new RgaDocument());

        if ("INSERT".equals(operation.getType())) {
            doc.integrate(operation.getElement());
        } else if ("DELETE".equals(operation.getType())) {
            doc.localDelete(operation.getTargetId());
        }

        // Broadcast to every subscriber (including the sender - the sender
        // ignores its own already-applied ops client-side, see index.html).
        // This keeps the server the single source of ordering truth.
        messagingTemplate.convertAndSend("/topic/document/" + docId, operation);
    }
}
