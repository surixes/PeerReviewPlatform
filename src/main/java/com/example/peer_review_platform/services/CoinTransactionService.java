package com.example.peer_review_platform.services;

public interface CoinTransactionService {

    void createCoinTransaction(Long userId, Integer amount, String reason);
}
