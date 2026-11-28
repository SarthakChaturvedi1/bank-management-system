package com.sarthak.bank;

import java.math.BigDecimal;

record Account(long id, String holderName, Type type, BigDecimal balance) {
    enum Type {
        SAVINGS, CURRENT
    }
}
