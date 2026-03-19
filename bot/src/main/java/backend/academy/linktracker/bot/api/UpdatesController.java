package backend.academy.linktracker.bot.api;

import backend.academy.linktracker.bot.api.dto.LinkUpdate;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/updates")
@Slf4j
public class UpdatesController {
    @PostMapping
    public ResponseEntity<Void> handleUpdate(@Valid @RequestBody LinkUpdate update) {
        log.atInfo().addKeyValue("update", update).log("Link update");
        return ResponseEntity.ok().build();
    }
}
