package com.banksystem.Interface;

import java.math.BigDecimal;

// [OOP - Abstraction] Kontrak interface untuk perilaku transaksi (setor dan tarik) tanpa detail implementasi.
public interface Transaksiable {

    void setor(BigDecimal nominal);

    boolean tarik(BigDecimal nominal);

}
