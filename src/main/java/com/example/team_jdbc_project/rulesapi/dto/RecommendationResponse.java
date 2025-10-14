package com.example.team_jdbc_project.rulesapi.dto;


import com.example.team_jdbc_project.rulesapi.dto.RecommendationResponse;
import com.example.team_jdbc_project.rulesapi.dto.RecommendationProduct;
import java.util.List;
import java.util.Objects;


public class RecommendationResponse {
    private String fullName;
    private List<RecommendationProduct> products;

    public RecommendationResponse() {
    }

    public RecommendationResponse(String fullName) {
        this.fullName = fullName;
    }

    public RecommendationResponse(String fullName, List<RecommendationProduct> products) {
        this.fullName = fullName;
        this.products = products;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public List<RecommendationProduct> getProducts() {
        return products;
    }

    public void setProducts(List<RecommendationProduct> products) {
        this.products = products;
    }

    public boolean hasProducts() {
        return products != null && !products.isEmpty();
    }

    public int getProductCount() {
        return products != null ? products.size() : 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        RecommendationResponse that = (RecommendationResponse) o;

        if (!Objects.equals(fullName, that.fullName)) return false;
        return Objects.equals(products, that.products);
    }

    @Override
    public int hashCode() {
        int result = fullName != null ? fullName.hashCode() : 0;
        result = 31 * result + (products != null ? products.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "RecommendationResponse{" +
                "fullName='" + fullName + '\'' +
                ", products=" + products +
                '}';
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String fullName;
        private List<RecommendationProduct> products;

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder products(List<RecommendationProduct> products) {
            this.products = products;
            return this;
        }

        public RecommendationResponse build() {
            return new RecommendationResponse(fullName, products);
        }
    }
}