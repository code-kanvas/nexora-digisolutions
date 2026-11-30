package com.nexora.nexora.digisolutions.service;

import com.nexora.nexora.digisolutions.dto.ChatRequest;
import com.nexora.nexora.digisolutions.dto.ChatTurn;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.test.web.client.MockRestServiceServer;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.hamcrest.Matchers.is;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

class OpenAiChatServiceTest {
    @Test
    void sendsBoundedConversationToResponsesApiAndExtractsReply() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        server.expect(requestTo("https://api.openai.com/v1/responses"))
                .andExpect(method(POST))
                .andExpect(header("Authorization", "Bearer test-key"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.model", is("gpt-4.1-mini")))
                .andExpect(jsonPath("$.input[0].role", is("user")))
                .andExpect(jsonPath("$.input[1].role", is("assistant")))
                .andExpect(jsonPath("$.input[2].content", is("Can you help with SEO?")))
                .andRespond(withSuccess("""
                        {"output":[{"type":"message","content":[{"type":"output_text","text":"Yes, we can help with SEO."}]}]}
                        """, MediaType.APPLICATION_JSON));
        OpenAiChatService service = new OpenAiChatService(
                restTemplate, "test-key", "gpt-4.1-mini");

        String reply = service.reply(new ChatRequest("Can you help with SEO?", List.of(
                new ChatTurn("user", "Hello"),
                new ChatTurn("assistant", "Hello! What can I help with?")
        )));

        assertEquals("Yes, we can help with SEO.", reply);
        server.verify();
    }

    @Test
    void failsClearlyWhenApiKeyIsNotConfigured() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        OpenAiChatService service = new OpenAiChatService(restTemplate, "", "gpt-4.1-mini");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.reply(new ChatRequest("Hello", List.of())));

        assertEquals(SERVICE_UNAVAILABLE, exception.getStatusCode());
        server.verify();
    }
}
