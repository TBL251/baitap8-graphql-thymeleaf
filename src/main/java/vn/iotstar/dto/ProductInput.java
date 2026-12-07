package vn.iotstar.dto;

public record ProductInput(
        String productName,
        int quantity,
        double unitPrice,
        String images,
        String description,
        double discount,
        short status,
        Long categoryId) {
}
