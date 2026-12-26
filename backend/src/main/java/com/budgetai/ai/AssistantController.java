package com.budgetai.ai;

import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
class AssistantController {

	private final AssistantService service;

	AssistantController(AssistantService service) {
		this.service = service;
	}

	@PostMapping(path = "/transactions/ai", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	AssistantResponse process(@RequestPart MultipartFile audio) throws IOException {
		return service.process(audio.getBytes());
	}

}
