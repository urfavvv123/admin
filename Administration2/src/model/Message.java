package model;

public class Message {
    private String id;
    private String content;
    private String sender; // "etudiant" or "admin"
    private String date;
    private String status; // "envoye", "vu", or "repondu"
    private String linkedRequestId;

    public Message(String id, String content, String sender, String date, String status, String linkedRequestId) {
        this.id = id;
        this.content = content;
        this.sender = sender;
        this.date = date;
        this.status = status;
        this.linkedRequestId = linkedRequestId;
    }

    public Message(String id, String content, String sender, String date, String status) {
        this(id, content, sender, date, status, null);
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getLinkedRequestId() { return linkedRequestId; }
    public void setLinkedRequestId(String linkedRequestId) { this.linkedRequestId = linkedRequestId; }
}
