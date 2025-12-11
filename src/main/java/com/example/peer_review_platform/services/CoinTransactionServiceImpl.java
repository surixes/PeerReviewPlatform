package com.example.peer_review_platform.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.peer_review_platform.models.entities.CoinTransaction;
import com.example.peer_review_platform.models.entities.User;
import com.example.peer_review_platform.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class CoinTransactionServiceImpl implements CoinTransactionService {

    private final UserRepository userRepository;

    @Transactional
    public void createCoinTransaction(Long userId, Integer amount, String reason) {
        User user = userRepository.findUserById(userId);
        Integer currentCoins = user.getCoins();
        user.setCoins(currentCoins + amount);

        CoinTransaction coinTransaction = new CoinTransaction();
        coinTransaction.setAmount(amount);
        coinTransaction.setUser(user);
        coinTransaction.setReason(reason);

        userRepository.save(user);
    }
    
}
