package com.budgetai.config;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.assertj.core.api.Assertions.assertThat;

/** O limite é aplicado pelo Tomcat, então o MockMvc não serve para este teste. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UploadLimitTests {

	@LocalServerPort
	private int port;

	@Test
	void rejectsFileAboveTheLimitWithClearMessage() throws Exception {
		String start = "--limite\r\nContent-Disposition: form-data; name=\"audio\"; filename=\"a.wav\"\r\n\r\n";
		var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/transactions/ai"))
			.header("Content-Type", "multipart/form-data; boundary=limite")
			.POST(BodyPublishers.concat(BodyPublishers.ofString(start),
					BodyPublishers.ofByteArray(new byte[10 * 1024 * 1024 + 1]),
					BodyPublishers.ofString("\r\n--limite--\r\n")))
			.build();

		try (HttpClient client = HttpClient.newHttpClient()) {
			var response = client.send(request, BodyHandlers.ofString());

			assertThat(response.statusCode()).isEqualTo(413);
			assertThat(response.body()).contains("O áudio deve ter no máximo 10 MB.");
		}
	}

}
