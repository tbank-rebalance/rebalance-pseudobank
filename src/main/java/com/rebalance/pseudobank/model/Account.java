package com.rebalance.pseudobank.model;

/** Тестовый банковский счёт и его внешний владелец. */
public record Account(String id, String ownerId, String currency) {}
