package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.client.dto.StackOverflowAnswerResponse;
import backend.academy.linktracker.scrapper.client.dto.StackOverflowQuestionResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface StackOverflowClient extends LinkFetchClient {
    @GetExchange("/questions/{id}?site={site}&key={key}")
    StackOverflowQuestionResponse getQuestion(@PathVariable long id);

    @GetExchange("/questions/{id}/answers?order=desc&sort=creation&site={site}&key={key}")
    StackOverflowAnswerResponse getAnswers(@PathVariable long id);
}
