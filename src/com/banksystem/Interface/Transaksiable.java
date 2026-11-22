package com.banksystem.Interface;

import java.math.BigDecimal;

public interface Transaksiable {

    void setor(BigDecimal nominal);

    boolean tarik(BigDecimal nominal);

}
