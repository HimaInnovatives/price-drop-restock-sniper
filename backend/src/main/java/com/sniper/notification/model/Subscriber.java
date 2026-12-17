package com.sniper.notification.model;

public class Subscriber {

    private Long userId;
    private String email;
    private String telegramChatId;

    private Double minPrice;
    private Double maxPrice;

    private Boolean notifyDrop;
    private Boolean notifyRestock;

    private Boolean emailEnabled;
    private Boolean telegramEnabled;

    public Subscriber(
            Long userId,
            String email,
            String telegramChatId,
            Double minPrice,
            Double maxPrice,
            Boolean notifyDrop,
            Boolean notifyRestock,
            Boolean emailEnabled,
            Boolean telegramEnabled) {

        this.userId = userId;
        this.email = email;
        this.telegramChatId = telegramChatId;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.notifyDrop = notifyDrop;
        this.notifyRestock = notifyRestock;
        this.emailEnabled = emailEnabled;
        this.telegramEnabled = telegramEnabled;
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getTelegramChatId() {
        return telegramChatId;
    }

    public Double getMinPrice() {
        return minPrice;
    }

    public Double getMaxPrice() {
        return maxPrice;
    }

    public Boolean getNotifyDrop() {
        return notifyDrop;
    }

    public Boolean getNotifyRestock() {
        return notifyRestock;
    }

    public Boolean getEmailEnabled() {
        return emailEnabled;
    }

    public Boolean getTelegramEnabled() {
        return telegramEnabled;
    }
}

