package com.example.peer_review_platform.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.peer_review_platform.models.entities.CoinTransaction;

@Repository
public interface CoinTransactionRepository extends JpaRepository<CoinTransaction, Integer> {
    
}
