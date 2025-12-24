package com.lobox.imdb.title.boundary;

import com.lobox.imdb.title.control.TitleService;
import com.lobox.imdb.title.control.dto.BestTitlesByYearDto;
import com.lobox.imdb.title.control.dto.SameDirectorWriterTitleDto;
import com.lobox.imdb.title.control.dto.TitleWithTwoActorsDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/titles")
public class TitleResource {
    private final TitleService titleService;

    public TitleResource(TitleService titleService) {
        this.titleService = titleService;
    }

    @GetMapping("/director-writer-alive")
    public List<SameDirectorWriterTitleDto> getTitlesWithSameDirectorAndWriterAlive() {
        return titleService.findTitlesWithSameDirectorAndWriterAlive();
    }

    @GetMapping("/by-actors")
    public List<TitleWithTwoActorsDto> getTitlesByActors(
            @RequestParam("actor1") String actor1,
            @RequestParam("actor2") String actor2
    ) {
        return titleService.findTitlesWithTwoActors(actor1, actor2);
    }

    @GetMapping("/best-by-genre")
    public List<BestTitlesByYearDto> getBestTitlesByGenre(
            @RequestParam("genre") String genre
    ) {
        return titleService.findBestTitlesByGenre(genre);
    }
}
