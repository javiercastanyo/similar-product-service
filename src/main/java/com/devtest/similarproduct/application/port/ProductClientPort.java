package com.devtest.similarproduct.application.port;

import com.devtest.similarproduct.domain.exception.ProductDetailNotFoundException;
import com.devtest.similarproduct.domain.exception.ProductServiceUnavailabilityException;
import com.devtest.similarproduct.domain.exception.SimilarProductNotFoundException;
import com.devtest.similarproduct.domain.model.Product;

import java.util.List;

public interface ProductClientPort {

  /**
     * Getting Similar Product Ids by ProductId
     * @param productId id of the Product
     * @return List<String> List of Similar Product Ids
     * @throws SimilarProductNotFoundException, ProductServiceUnavailabilityException
     */
    List<String> getSimilarProductIdsByProductId(String productId) throws SimilarProductNotFoundException, ProductServiceUnavailabilityException;

    /**
     * Getting Product by ProductId
     * @param productId id of the Product
     * @return Product
     * @throws ProductDetailNotFoundException, ProductServiceUnavailabilityException
     */
    Product getProductById(String productId) throws ProductDetailNotFoundException, ProductServiceUnavailabilityException;

}
