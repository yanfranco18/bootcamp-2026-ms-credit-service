package bootcamp.micro.credit_service.client;

import bootcamp.micro.credit_service.client.dto.CustomerExternalResponse;
import reactor.core.publisher.Mono;

public interface CustomerClient {
    Mono<CustomerExternalResponse> getCustomerById(String id);
}
