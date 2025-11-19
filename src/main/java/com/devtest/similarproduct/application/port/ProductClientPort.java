package com.devtest.similarproduct.application.port;

import com.devtest.similarproduct.domain.exception.ProductNotFoundException;
import com.devtest.similarproduct.domain.exception.ProductServiceUnavailableException;
import com.devtest.similarproduct.domain.model.ProductDetail;

import java.util.List;

public interface ProductClientPort {

    /**
     * Getting Similar Products Ids of ProductId
     * @param productId
     * @return List Ids of Similar Products
     * @throws ProductServiceUnavailableException
     */
    List<String> getSimilarProductIdsByProductId(String productId);

    /**
     * Getting Product Detail by ProductId
     * @param productId
     * @return ProductDetail
     * @throws ProductServiceUnavailableException
     * @throws ProductNotFoundException
     */
    ProductDetail getProductDetailById(String productId);

}
