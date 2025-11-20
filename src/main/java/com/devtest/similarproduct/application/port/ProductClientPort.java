package com.devtest.similarproduct.application.port;

import com.devtest.similarproduct.domain.exception.ProductNotFoundException;
import com.devtest.similarproduct.domain.exception.ProductServiceUnavailableException;
import com.devtest.similarproduct.domain.exception.SimilarProductNotFoundException;
import com.devtest.similarproduct.domain.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductClientPort {

  /**
     * Getting Similar Product Ids by ProductId
     * @param productId id of the Product
     * @return List<String> List of Similar Product Ids
     * @throws SimilarProductNotFoundException, ProductServiceUnavailableException
     */
    List<String> getSimilarProductIdsByProductId(String productId) throws SimilarProductNotFoundException, ProductServiceUnavailableException;

    /**
     * Getting Product by ProductId
     * @param productId id of the Product
     * @return Optional<Product>
     * @throws ProductNotFoundException, ProductServiceUnavailableException
     */
    Optional<Product> getProductById(String productId) throws ProductNotFoundException, ProductServiceUnavailableException;

}
