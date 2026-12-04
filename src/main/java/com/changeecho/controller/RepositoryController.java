
package com.changeecho.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.changeecho.model.Repository;
import com.changeecho.model.RepositoryRepository;

@RestController
@RequestMapping("/api/repositories")
public class RepositoryController {

    private final RepositoryRepository repositoryRepository;

    public RepositoryController(RepositoryRepository repositoryRepository) {
        this.repositoryRepository = repositoryRepository;
    }

    @GetMapping("/test")
    public String test() {
        return "Repository Controller is working!";
    }

    @PostMapping
    public Repository addRepository(@RequestBody Repository repository) {
        return repositoryRepository.save(repository);
    }

    @GetMapping
    public List<Repository> getAllRepositories() {
        return repositoryRepository.findAll();
    }
}
