package bootcamp.micro.credit_service.client.dto;

public record CustomerExternalResponse(
        String id,
        String name,
        String type,
        String taxId
) {}
