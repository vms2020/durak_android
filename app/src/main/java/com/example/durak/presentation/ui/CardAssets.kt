package com.example.durak.presentation.ui

import com.example.durak.domain.model.Card as GameCard

/**
 * Маппит доменную карту в имя SVG-файла из durak-online.
 *
 * Именование в web: {rank}_{suit}.svg
 *   rank: 6..10 | jack | queen | king | ace
 *   suit: hearts | diamonds | clubs | spades
 *
 * Домен получает с сервера:
 *   rank: "6".."10", "J", "Q", "K", "A"   (или уже "jack".."ace")
 *   suit: "♥", "♦", "♣", "♠"
 */
object CardAssets {

    private const val ASSET_PREFIX = "file:///android_asset/cards/"

    fun fileName(card: GameCard): String =
        "${rankName(card.rank)}_${suitName(card.suit)}.svg"

    fun assetUri(card: GameCard): String = ASSET_PREFIX + fileName(card)

    const val BACK_URI: String = "${ASSET_PREFIX}back.svg"

    private fun rankName(raw: String): String = when (raw.trim().uppercase()) {
        "J", "JACK", "В" -> "jack"
        "Q", "QUEEN", "Д" -> "queen"
        "K", "KING", "К" -> "king"
        "A", "ACE", "Т" -> "ace"
        "6", "7", "8", "9", "10" -> raw.trim()
        else -> raw.trim()  // на случай нестандартного значения
    }

    private fun suitName(raw: String): String = when (raw.trim().uppercase()) {
        "♥", "HEARTS" -> "hearts"
        "♦", "DIAMONDS" -> "diamonds"
        "♣", "CLUBS" -> "clubs"
        "♠", "SPADES" -> "spades"
        else -> "spades"
    }
}

