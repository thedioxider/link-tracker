package backend.academy.linktracker.bot.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.util.List;

public record LinkUpdate(
        long id,
        @NotNull URI url,
        @NotBlank String description,
        @NotEmpty List<Long> tgChatIds) {}
