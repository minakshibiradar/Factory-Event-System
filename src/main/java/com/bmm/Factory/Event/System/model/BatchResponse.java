package com.bmm.Factory.Event.System.model;





import java.util.ArrayList;
import java.util.List;

/**
 * Response object for batch event ingestion endpoint.
 */

public class BatchResponse {

    private int accepted = 0;
    private int deduped = 0;
    private int updated = 0;
    private int rejected = 0;
    private List<Rejection> rejections = new ArrayList<>();

    public BatchResponse() {
    }

    public BatchResponse(int accepted, int deduped, int updated, int rejected, List<Rejection> rejections) {
        this.accepted = accepted;
        this.deduped = deduped;
        this.updated = updated;
        this.rejected = rejected;
        this.rejections = rejections;
    }

    public int getAccepted() {
        return accepted;
    }

    public void setAccepted(int accepted) {
        this.accepted = accepted;
    }

    public int getDeduped() {
        return deduped;
    }

    public void setDeduped(int deduped) {
        this.deduped = deduped;
    }

    public int getUpdated() {
        return updated;
    }

    public void setUpdated(int updated) {
        this.updated = updated;
    }

    public int getRejected() {
        return rejected;
    }

    public void setRejected(int rejected) {
        this.rejected = rejected;
    }

    public List<Rejection> getRejections() {
        return rejections;
    }

    public void setRejections(List<Rejection> rejections) {
        this.rejections = rejections;
    }

    public void addRejection(Rejection rejection) {
        this.rejections.add(rejection);
    }

}
