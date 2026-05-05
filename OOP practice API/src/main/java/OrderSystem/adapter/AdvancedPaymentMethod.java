package OrderSystem.adapter;

import java.math.BigDecimal;

public class AdvancedPaymentMethod {
    public void MoMoPay(BigDecimal amount) {
        System.out.println("you paid " + amount + " by MOMO");
    }
    public void VNPay(BigDecimal amount) {
        System.out.println("you paid " + amount + " by VNPay");
    }

    public void ZaloPay(BigDecimal amount) {
        System.out.println("you paid " + amount + " by ZaloPay");
    }
}
