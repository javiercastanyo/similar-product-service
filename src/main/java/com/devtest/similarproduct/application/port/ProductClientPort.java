package com.devtest.similarproduct.application.port;

import com.devtest.similarproduct.domain.exception.ProductDetailNotFoundException;
import com.devtest.similarproduct.domain.exception.SimilarProductNotFoundException;
import com.devtest.similarproduct.domain.model.ProductDetail;

import java.util.List;

public interface ProductClientPort {

    /**
     * Getting Similar Products Ids of ProductId
     * @param productId
     * @return List Ids of Similar Products
     * @throws SimilarProductNotFoundException
     */
    List<String> getSimilarProductIdsByProductId(String productId) throws SimilarProductNotFoundException;

    /**
     * Getting Product Detail by ProductId
     * @param productId
     * @return Product Detail
     * @throws ProductDetailNotFoundException
     */
    ProductDetail getProductDetailById(String productId) throws ProductDetailNotFoundException;

}
