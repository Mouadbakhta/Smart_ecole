package ma.ensa.registration.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.web.client.RestClient;
@Configuration
public class RestClientConfig {
 @Bean
 RestClient academicRestClient(
         @Value("${academic.service.url:http://localhost:8081}") String url)
 {
  return RestClient.builder().baseUrl(url).build();
 }
}
