package backend.academy.linktracker.scrapper.api;

import backend.academy.linktracker.scrapper.api.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.api.dto.LinkResponse;
import backend.academy.linktracker.scrapper.api.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.api.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.data.LinkRepository;
import backend.academy.linktracker.scrapper.data.model.Link;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/links")
@RequiredArgsConstructor
public class LinksController {
    public static final String TG_CHAT_ID = "Tg-Chat-Id";

    private final LinkRepository linkRepository;

    @GetMapping
    public ResponseEntity<ListLinksResponse> getAllTracked(@RequestHeader(TG_CHAT_ID) long chatId) {
        List<Link> links = linkRepository.findAllTracked(chatId);
        return ResponseEntity.ok(
                new ListLinksResponse(links.stream().map(LinkResponse::from).toList(), links.size()));
    }

    @PostMapping
    public ResponseEntity<LinkResponse> trackLink(
            @RequestHeader(TG_CHAT_ID) long chatId, @Valid @RequestBody AddLinkRequest request) {
        Link link = linkRepository.track(chatId, request.url(), request.tags(), request.filters());
        return ResponseEntity.ok(LinkResponse.from(link));
    }

    @DeleteMapping
    public ResponseEntity<LinkResponse> untrackLink(
            @RequestHeader(TG_CHAT_ID) long chatId, @Valid @RequestBody RemoveLinkRequest request) {
        Link link = linkRepository.untrack(chatId, request.url());
        return ResponseEntity.ok(LinkResponse.from(link));
    }
}
