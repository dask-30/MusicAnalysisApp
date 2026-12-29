package org.example.backend.omr;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Component
public class OmrClient {

    private final RestClient client;

    public OmrClient(@Value("${omr.url}") String url) {
        // HTTP/1.1: the JDK's HTTP/2 upgrade attempt can confuse uvicorn
        var http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofMinutes(16));
        this.client = RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }

    public byte[] recognize(List<MultipartFile> photos) {
        var body = new LinkedMultiValueMap<String, Object>();
        photos.forEach(photo -> body.add("files", photo.getResource())); // keeps order
        try {
            return client.post()
                    .uri("/recognize")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(byte[].class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == 422) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                        "No readable sheet music found", e);
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Recognition failed", e);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Recognition failed", e);
        }
    }
}
