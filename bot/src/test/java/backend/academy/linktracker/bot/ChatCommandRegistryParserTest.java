package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.commands.ChatCommand;
import backend.academy.linktracker.bot.commands.ChatCommandInvocation;
import backend.academy.linktracker.bot.commands.ChatCommandRegistry;
import backend.academy.linktracker.bot.commands.HelpChatCommand;
import backend.academy.linktracker.bot.commands.InfoChatCommand;
import backend.academy.linktracker.bot.commands.StartChatCommand;
import backend.academy.linktracker.bot.commands.UndefinedChatCommand;
import backend.academy.linktracker.bot.commands.UndefinedChatCommandFactory;
import backend.academy.linktracker.bot.properties.TelegramProperties;
import com.pengrad.telegrambot.model.Message;
import java.util.List;
import java.util.Optional;
import org.assertj.core.api.WithAssertions;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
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
        Optional<ChatCommandInvocation> invocationOptional = chatCommandRegistry.parseString("/start");

        assertThat(invocationOptional.isPresent()).isTrue();
        ChatCommandInvocation commandInvocation = invocationOptional.get();
        assertThat(commandInvocation.delegate()).isInstanceOf(StartChatCommand.class);
        assertThat(commandInvocation.body()).isNullOrEmpty();
    }

    @Test
    void infoCommand_urlBody() {
        Optional<ChatCommandInvocation> invocationOptional =
                chatCommandRegistry.parseString("/info https://github.com");

        assertThat(invocationOptional.isPresent()).isTrue();
        ChatCommandInvocation commandInvocation = invocationOptional.get();
        assertThat(commandInvocation.delegate()).isInstanceOf(InfoChatCommand.class);
        assertThat(commandInvocation.body()).isEqualTo("https://github.com");
    }

    @Test
    void helpCommand_withBotUsername() {
        Optional<ChatCommandInvocation> invocationOptional = chatCommandRegistry.parseString("/help@botName");

        assertThat(invocationOptional.isPresent()).isTrue();
        ChatCommandInvocation commandInvocation = invocationOptional.get();
        assertThat(commandInvocation.delegate()).isInstanceOf(HelpChatCommand.class);
    }

    @Test
    void nonexistentCommand() {
        Optional<ChatCommandInvocation> invocationOptional = chatCommandRegistry.parseString("/nonexistent");

        assertThat(invocationOptional.isPresent()).isTrue();
        ChatCommandInvocation commandInvocation = invocationOptional.get();
        assertThat(commandInvocation.delegate()).isInstanceOf(UndefinedChatCommand.class);
        assertThat(commandInvocation.delegate().name()).isEqualTo("nonexistent");
    }

    @Test
    void plainText_noCommand() {
        Optional<ChatCommandInvocation> invocationOptional = chatCommandRegistry.parseString("hello world");
        assertThat(invocationOptional.isPresent()).isFalse();
    }

    @Test
    void customCommand_withCustomPrefix() {
        chatCommandRegistry = new ChatCommandRegistry(
                List.of(new ChatCommand() {
                    public String prefix() {
                        return "#!";
                    }

                    public String name() {
                        return "shebang";
                    }

                    public String description() {
                        return "";
                    }

                    public void handle(String body, @NonNull Message message) {}
                }),
                telegramProperties,
                undefinedChatCommandFactory);

        Optional<ChatCommandInvocation> invocationOptional = chatCommandRegistry.parseString("#!shebang");

        assertThat(invocationOptional.isPresent()).isTrue();
        ChatCommandInvocation commandInvocation = invocationOptional.get();
        // how??
        // assertThat(commandInvocation.delegate()).isInstanceOf()
        assertThat(commandInvocation.delegate().prefix()).isEqualTo("#!");
        assertThat(commandInvocation.delegate().name()).isEqualTo("shebang");
    }
}
