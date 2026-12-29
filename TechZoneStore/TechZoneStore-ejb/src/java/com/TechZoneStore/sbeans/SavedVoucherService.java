package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.*;
import jakarta.ejb.*;
import jakarta.persistence.*;
import java.util.*;
import java.util.stream.Collectors;

@Stateless
@LocalBean
public class SavedVoucherService {
    @EJB private MockPaymentService payment;
    @PersistenceContext(unitName="TechZoneStore-ejbPU") private EntityManager em;

    public static boolean available(Discounts d, Date now) {
        return d != null && d.getActive() && d.getUsedCount() < d.getUsageLimit()
                && (d.getStartDate()==null || !now.before(d.getStartDate()))
                && (d.getEndDate()==null || !now.after(d.getEndDate()));
    }

    public List<String> savedCodes(String owner) {
        return em.createQuery("SELECT d.discountCode FROM TZSavedVoucher s, Discounts d WHERE s.accountId=:owner AND s.discountId=d.discountId",String.class)
                .setParameter("owner",owner).getResultList().stream()
                .filter(Objects::nonNull).map(code->code.trim().toUpperCase(Locale.ROOT)).distinct().collect(Collectors.toList());
    }

    public List<String> change(String owner, String rawCode, boolean save) {
        payment.lockOwner(owner);
        String code=rawCode==null?"":rawCode.trim().toUpperCase(Locale.ROOT);
        if(code.isEmpty() || code.length()>30) throw new MockPaymentService.Problem("Mã voucher không hợp lệ.");
        Discounts discount=em.createQuery("SELECT d FROM Discounts d WHERE UPPER(TRIM(d.discountCode))=:code",Discounts.class)
                .setParameter("code",code).getResultList().stream().findFirst().orElse(null);
        if(discount==null || (save && !available(discount,new Date()))) throw new MockPaymentService.Problem("Voucher không còn khả dụng.");
        List<SavedVoucher> existing=em.createQuery("SELECT s FROM TZSavedVoucher s WHERE s.accountId=:owner AND s.discountId=:discount",SavedVoucher.class)
                .setParameter("owner",owner).setParameter("discount",discount.getDiscountId()).getResultList();
        if(save && existing.isEmpty()) em.persist(new SavedVoucher(owner,discount.getDiscountId()));
        if(!save) existing.forEach(em::remove);
        em.flush();
        return savedCodes(owner);
    }
}
