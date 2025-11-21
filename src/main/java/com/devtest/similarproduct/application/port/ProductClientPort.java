package com.devtest.similarproduct.application.port;

import com.devtest.similarproduct.domain.exception.ProductNotFoundException;
import com.devtest.similarproduct.domain.exception.ProductServiceInternalErrorException;
import com.devtest.similarproduct.domain.exception.SimilarProductNotFoundException;
import com.devtest.similarproduct.domain.model.Product;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

public interface ProductClientPort {

    /**
     * Getting Similar Product Ids by ProductId
     * @param productId id of the Product
     * @return List<String>
     * @throws SimilarProductNotFoundException, ProductServiceInternalErrorException
     */
    List<String> getSimilarProductIdsByProductId(String productId) throws SimilarProductNotFoundException, ProductServiceInternalErrorException;

    /**
     * Getting Product by ProductId
     * @param productId id of the Product
     * @return Mono<Product>
     * @throws ProductNotFoundException, ProductServiceInternalErrorException
     */
    Mono<Product> getProductById(String productId) throws ProductNotFoundException, ProductServiceInternalErrorException;

}
