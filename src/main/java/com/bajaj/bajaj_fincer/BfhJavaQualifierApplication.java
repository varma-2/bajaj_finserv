package com.bajaj.bajaj_fincer;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class BfhJavaQualifierApplication implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(BfhJavaQualifierApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		RestTemplate restTemplate = new RestTemplate();

		// 1. Register webhook with your details
		String registerUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

		Map<String, String> requestBody = new HashMap<>();
		requestBody.put("name", "Mudhuluri Lakshmi Narayana Varma");
		requestBody.put("regNo", "22BCE9592");
		requestBody.put("email", "narayana.22bce9592@vitapstudent.ac.in");

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

		ResponseEntity<WebHookResponse> response = restTemplate.exchange(
				registerUrl,
				HttpMethod.POST,
				entity,
				WebHookResponse.class);

		WebHookResponse webHookResponse = response.getBody();
		if (webHookResponse != null) {
			String webhookUrl = webHookResponse.getWebhookUrl();
			String accessToken = webHookResponse.getAccessToken();

			System.out.println("Webhook URL: " + webhookUrl);
			System.out.println("Access Token: " + accessToken);

			// 2. SQL query (for Question 2 → even regNo)
			String finalSQL = """
					SELECT e.EMP_ID,
					       e.FIRST_NAME,
					       e.LAST_NAME,
					       d.DEPARTMENT_NAME,
					       COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT
					FROM EMPLOYEE e
					JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
					LEFT JOIN EMPLOYEE e2
					       ON e.DEPARTMENT = e2.DEPARTMENT
					      AND e2.DOB > e.DOB
					GROUP BY e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, d.DEPARTMENT_NAME
					ORDER BY e.EMP_ID DESC;
					""";

			// 3. Submit SQL query to webhook
			Map<String, String> sqlBody = new HashMap<>();
			sqlBody.put("finalQuery", finalSQL);

			HttpHeaders sqlHeaders = new HttpHeaders();
			sqlHeaders.setContentType(MediaType.APPLICATION_JSON);
			sqlHeaders.setBearerAuth(accessToken);

			HttpEntity<Map<String, String>> sqlEntity = new HttpEntity<>(sqlBody, sqlHeaders);

			ResponseEntity<String> submitResponse = restTemplate.exchange(
					webhookUrl,
					HttpMethod.POST,
					sqlEntity,
					String.class);

			System.out.println("Submission Response: " + submitResponse.getBody());
		} else {
			System.out.println("Webhook registration failed.");
		}
	}
}
