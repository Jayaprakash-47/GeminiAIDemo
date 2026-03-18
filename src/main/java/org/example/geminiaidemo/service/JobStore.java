package org.example.geminiaidemo.service;

import org.example.geminiaidemo.model.DocumentJob;
import org.springframework.stereotype.Component;
import java.util.concurrent.ConcurrentHashMap;

// Thread-safe in-memory job registry
// Production: replace with Redis or DB-backed store
@Component
public class JobStore {

    private final ConcurrentHashMap<String, DocumentJob> store = new ConcurrentHashMap<>();

    public void save(DocumentJob job)      { store.put(job.getJobId(), job); }
    public DocumentJob get(String jobId)   { return store.get(jobId); }
    public boolean exists(String jobId)    { return store.containsKey(jobId); }
    public int size()                      { return store.size(); }
}