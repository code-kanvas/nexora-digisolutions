package com.nexora.nexora.digisolutions;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class NexoraDigisolutionsApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void homepageIncludesSharedWordmarkAndChatWidget() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Nexora Assistant")))
				.andExpect(content().string(containsString("/js/chat.js")))
				.andExpect(content().string(containsString("nexora-full-logo")))
				.andExpect(content().string(containsString("/images/nexora-logo.svg")))
				.andExpect(content().string(containsString("/images/nexora-favicon.svg")));
	}

	@Test
	void faviconIsServedAsSvg() throws Exception {
		mockMvc.perform(get("/images/nexora-favicon.svg"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.parseMediaType("image/svg+xml")));
	}

	@Test
	void fullLogoLockupIsServedAsSvg() throws Exception {
		mockMvc.perform(get("/images/nexora-logo.svg"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.parseMediaType("image/svg+xml")))
				.andExpect(content().string(containsString(">NEX</tspan>")))
				.andExpect(content().string(containsString(">ORA</tspan>")))
				.andExpect(content().string(containsString(">DIGISOLUTIONS</text>")));
	}

	@Test
	void chatEndpointIsPublicAndReturnsUnavailableWithoutApiKey() throws Exception {
		mockMvc.perform(post("/api/chat")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"message\":\"Hello\",\"history\":[]}"))
				.andExpect(status().isServiceUnavailable());
	}

	@Test
	void chatEndpointRejectsOversizedMessages() throws Exception {
		String oversizedMessage = "a".repeat(2001);
		mockMvc.perform(post("/api/chat")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"message\":\"" + oversizedMessage + "\",\"history\":[]}"))
				.andExpect(status().isBadRequest());
	}
}
