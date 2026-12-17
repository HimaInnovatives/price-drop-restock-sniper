package com.sniper.price_poller.adapter;

import com.sniper.price_poller.dto.StoreProductResponse;

public interface StoreAdapter {

    String getStoreName();

    boolean supports(String productUrl);

    StoreProductResponse resolveProduct(String productUrl);

    StoreProductResponse fetchProduct(String storeProductId);
}
