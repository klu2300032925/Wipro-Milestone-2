package com.wipro.marks;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MarksService {
    private final MarksRepository repository;

    public MarksService(MarksRepository repository) { this.repository = repository; }

    public List<Marks> findAll() { return repository.findAll(); }

    public Marks findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Marks not found"));
    }

    public Marks create(Marks item) {
        item.setId(null);
        return repository.save(item);
    }

    public Marks update(Long id, Marks item) {
        findById(id);
        item.setId(id);
        return repository.save(item);
    }

    public void delete(Long id) { repository.delete(findById(id)); }
}
