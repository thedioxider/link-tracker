package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.commands.ChatCommand;
import backend.academy.linktracker.bot.commands.ChatCommandRegistry;
import backend.academy.linktracker.bot.commands.HelpChatCommand;
import backend.academy.linktracker.bot.commands.StartChatCommand;
import backend.academy.linktracker.bot.commands.UndefinedChatCommand;
import backend.academy.linktracker.bot.commands.UndefinedChatCommandFactory;
import backend.academy.linktracker.bot.properties.TelegramProperties;
import java.util.List;
import java.util.Optional;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@EnableWireMock
class ChatCommandRegistryParserTest implements WithAssertions {
    @MockitoBean
    TelegramBotListener telegramBotListener;

    @Autowired
    List<ChatCommand> chatCommands;

    @Autowired
    TelegramProperties telegramProperties;

    UndefinedChatCommandFactory undefinedChatCommandFactory;

    ChatCommandRegistry chatCommandRegistry;

    @BeforeEach
    void createChatCommandRegistry() {
        this.undefinedChatCommandFactory = new UndefinedChatCommandFactory(Mockito.mock(TelegramLoggedBot.class));
        this.chatCommandRegistry =
                new ChatCommandRegistry(chatCommands, telegramProperties, undefinedChatCommandFactory);
    }

    @Test
    void startCommand_noBody() {
        Optional<ChatCommand> command = chatCommandRegistry.parseString("/start");

        assertThat(command.isPresent()).isTrue();
        assertThat(command.get()).isInstanceOf(StartChatCommand.class);
    }

    @Test
    void helpCommand_withBotUsername() {
        Optional<ChatCommand> command = chatCommandRegistry.parseString("/help@botName");

        assertThat(command.isPresent()).isTrue();
        assertThat(command.get()).isInstanceOf(HelpChatCommand.class);
    }

    @Test
    void nonexistentCommand() {
        Optional<ChatCommand> command = chatCommandRegistry.parseString("/nonexistent");

        assertThat(command.isPresent()).isTrue();
        assertThat(command.get()).isInstanceOf(UndefinedChatCommand.class);
        assertThat(command.get().name()).isEqualTo("nonexistent");
    }

    @Test
    void plainText_noCommand() {
        Optional<ChatCommand> command = chatCommandRegistry.parseString("hello world");

        assertThat(command.isPresent()).isFalse();
    }
}
