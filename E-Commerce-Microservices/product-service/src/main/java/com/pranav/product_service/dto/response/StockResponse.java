package com.pranav.product_service.dto.response;

public class StockResponse {
	private Long productId;
	private String productName;
	private Integer quantityAvailable;

	public StockResponse(Long productId, String productName, Integer quantityAvailable) {
		this.productId = productId;
		this.productName = productName;
		this.quantityAvailable = quantityAvailable;
	}

	public Long getProductId() {
		return productId;
	}

	public void setProductId(Long productId) {
		this.productId = productId;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public Integer getQuantityAvailable() {
		return quantityAvailable;
	}

	public void setQuantityAvailable(Integer quantityAvailable) {
		this.quantityAvailable = quantityAvailable;
	}

}