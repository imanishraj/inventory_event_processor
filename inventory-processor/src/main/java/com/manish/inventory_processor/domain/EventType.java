package com.manish.inventory_processor.domain;

public enum EventType {
    STOCK_IN,       // goods received
    STOCK_OUT,      // goods shipped
    ADJUSTMENT      // manual correction
}
