package backend.academy.linktracker.bot;

import org.assertj.core.api.WithAssertions;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@EnableWireMock
public abstract class CommonIT implements WithAssertions {
    @MockitoBean
    protected TelegramBotListener telegramBotListener;

    @MockitoBean
    protected TelegramLoggedBot telegramLoggedBot;
}
