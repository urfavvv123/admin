package model;

public class DocumentRequest {
    private String id;
    private String type;
    private String date;
    private String status; // "validée", "en_attente", or "refusée"
    private String motif;
    private String fileName;

    public DocumentRequest(String id, String type, String date, String status, String motif, String fileName) {
        this.id = id;
        this.type = type;
        this.date = date;
        this.status = status;
        this.motif = motif;
        this.fileName = fileName;
    }

    public DocumentRequest(String id, String type, String date, String status, String motif) {
        this(id, type, date, status, motif, null);
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
}
