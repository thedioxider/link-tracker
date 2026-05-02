package backend.academy.linktracker.scrapper;

import backend.academy.linktracker.scrapper.data.model.GitHubLink;
import backend.academy.linktracker.scrapper.data.model.StackOverflowLink;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {
    @Bean
    Jackson2ObjectMapperBuilderCustomizer registerLinkStateSubtypes() {
        return builder -> builder.postConfigurer(mapper ->
                mapper.registerSubtypes(GitHubLink.State.class, StackOverflowLink.State.class));
    }
}
