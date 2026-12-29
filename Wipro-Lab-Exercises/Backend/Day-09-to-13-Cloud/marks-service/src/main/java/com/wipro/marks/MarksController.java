package com.wipro.marks;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/marks")
public class MarksController {
    private final MarksService service;

    public MarksController(MarksService service) { this.service = service; }

    @GetMapping
    public List<Marks> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public Marks one(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Marks create(@RequestBody Marks item) { return service.create(item); }

    @PutMapping("/{id}")
    public Marks update(@PathVariable Long id, @RequestBody Marks item) { return service.update(id, item); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
