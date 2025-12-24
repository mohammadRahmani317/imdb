package com.lobox.imdb.importdata.boundary;

import com.lobox.imdb.importdata.control.ImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/import")
@RequiredArgsConstructor
public class ImportResource {

    private final ImportService importService;

    @PostMapping
    public ResponseEntity<String> importAll() {
        importService.importAll();
        return ResponseEntity.ok("Import started");
    }
}
