package com.example.randevu.service.auth;

import com.example.randevu.form.RecaptchaResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Service
public class CaptchaService {

    private static final Logger log = LoggerFactory.getLogger(CaptchaService.class);

    private final String secretKey;
    private final String verifyUrl;
    private final float minSkor;
    private final RestTemplate restTemplate;

    public CaptchaService(@Value("${google.recaptcha.secret-key}") String secretKey,
                          @Value("${google.recaptcha.verify-url}") String verifyUrl,
                          @Value("${google.recaptcha.min-skor:0.5}") float minSkor) {
        this.secretKey = secretKey;
        this.verifyUrl = verifyUrl;
        this.minSkor = minSkor;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.restTemplate = new RestTemplate(factory);
    }

    public boolean verifyCaptcha(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        try {
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("secret", secretKey);
            params.add("response", token);

            RecaptchaResponse response = restTemplate.postForObject(verifyUrl, params, RecaptchaResponse.class);

            return response != null
                    && response.isSuccess()
                    && response.getScore() >= minSkor
                    && "login".equals(response.getAction());
        } catch (Exception e) {
            log.warn("reCAPTCHA doğrulaması yapılamadı: {}", e.getMessage());
            return false;
        }
    }
}