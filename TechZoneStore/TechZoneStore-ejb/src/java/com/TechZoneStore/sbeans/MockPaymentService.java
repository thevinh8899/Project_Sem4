package com.TechZoneStore.sbeans;

import com.TechZoneStore.ebeans.*;
import jakarta.ejb.ApplicationException;
import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.persistence.*;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;

/** Server-side card and ledger service. Methods join the checkout JTA transaction. */
@Stateless
@LocalBean
public class MockPaymentService {
    public static final long MAX_TOPUP = 200_000_000L;
    public static final long MAX_BALANCE = 1_000_000_000L;
    public static final String PROVIDER = "Thẻ ngân hàng giả lập";
    private static final Set<String> BANKS = Set.of("TechZone Bank", "Vietcombank (giả lập)", "BIDV (giả lập)", "Techcombank (giả lập)", "MB Bank (giả lập)", "ACB (giả lập)", "VPBank (giả lập)", "TPBank (giả lập)", "VietinBank (giả lập)", "Agribank (giả lập)");
    @PersistenceContext(unitName="TechZoneStore-ejbPU")
    private EntityManager em;

    @ApplicationException(rollback=true)
    public static class Problem extends RuntimeException {
        public Problem(String message) { super(message); }
    }
    public static String validateRequest(String id) {
        if (id == null || !id.matches("[a-zA-Z0-9-]{16,64}")) throw new Problem("Mã yêu cầu không hợp lệ.");
        return id;
    }
    public static long parseAmount(String raw, boolean zeroAllowed) {
        try {
            long amount = Long.parseLong(raw == null || raw.isBlank() ? "0" : raw);
            if (amount < 0 || amount > MAX_TOPUP || (amount == 0 && !zeroAllowed) || (amount > 0 && amount < 1000))
                throw new NumberFormatException();
            return amount;
        } catch (NumberFormatException e) {
            throw new Problem("Số tiền nạp phải từ 1.000 đến 200.000.000 ₫ (hoặc 0 nếu không nạp).");
        }
    }
    private String validateLast4(String number) {
        String digits = number == null ? "" : number.replace(" ", "").replace("-", "");
        // Only the explicitly synthetic TechZone identifier, not a real PAN.
        if (!digits.matches("990000000000[0-9]{4}")) throw new Problem("Chỉ dùng số thẻ giả lập 9900 0000 0000 XXXX.");
        return digits.substring(12);
    }
    public void lockOwner(String accountId) {
        Accounts a = em.find(Accounts.class, accountId, LockModeType.PESSIMISTIC_WRITE);
        if (a == null || !a.getActive() || a.getCustomerId() == null) throw new Problem("Vui lòng đăng nhập bằng tài khoản khách hàng.");
    }
    public Orders lockOrder(String id) { return em.find(Orders.class, id, LockModeType.PESSIMISTIC_WRITE); }
    public Inventory lockInventory(String id) { Inventory i=em.find(Inventory.class,id,LockModeType.PESSIMISTIC_WRITE); if(i!=null) em.refresh(i,LockModeType.PESSIMISTIC_WRITE); return i; }
    public Discounts lockDiscount(String id) { Discounts d=em.find(Discounts.class,id,LockModeType.PESSIMISTIC_WRITE); if(d!=null) em.refresh(d,LockModeType.PESSIMISTIC_WRITE); return d; }
    public boolean ready() {
        em.createQuery("SELECT COUNT(c) FROM TZMockCard c", Long.class).getSingleResult();
        em.createQuery("SELECT COUNT(t) FROM TZMockTransaction t", Long.class).getSingleResult();
        return true;
    }
    public List<MockCard> cards(String accountId) {
        return em.createQuery("SELECT c FROM TZMockCard c WHERE c.accountId=:owner AND c.active=true ORDER BY c.preferred DESC, c.createdAt",MockCard.class)
                .setParameter("owner",accountId).getResultList();
    }
    public List<MockTransaction> transactions(String accountId) {
        return em.createQuery("SELECT t FROM TZMockTransaction t WHERE t.accountId=:owner ORDER BY t.createdAt DESC, t.id DESC",MockTransaction.class)
                .setParameter("owner",accountId).getResultList();
    }
    public MockTransaction findRequest(String accountId,String requestId) {
        if (requestId == null || requestId.isBlank()) return null;
        return em.createQuery("SELECT t FROM TZMockTransaction t WHERE t.accountId=:owner AND t.requestId=:request", MockTransaction.class)
                .setParameter("owner",accountId).setParameter("request",requestId).getResultList().stream().findFirst().orElse(null);
    }
    private MockCard ownedCard(String accountId,String cardId,boolean active) {
        MockCard card = em.find(MockCard.class,cardId,LockModeType.PESSIMISTIC_WRITE);
        if (card==null || !accountId.equals(card.getAccountId()) || (active && !card.isActive()))
            throw new Problem("Không tìm thấy thẻ trong tài khoản của bạn.");
        return card;
    }
    public MockCard cardForReceipt(String accountId,String cardId) { return ownedCard(accountId,cardId,true); }
    private MockCard link(String owner,String number,String bank,String holder,String expiry) {
        String last4=validateLast4(number);
        String name=holder==null?"":holder.trim();
        if(bank==null || !BANKS.contains(bank) || name.isEmpty() || name.length()>100) throw new Problem("Vui lòng chọn ngân hàng giả lập và nhập tên chủ thẻ hợp lệ.");
        try { if (YearMonth.parse(expiry).isBefore(YearMonth.now())) throw new IllegalArgumentException(); }
        catch(RuntimeException e) { throw new Problem("Ngày hết hạn không hợp lệ."); }
        MockCard old=em.createQuery("SELECT c FROM TZMockCard c WHERE c.accountId=:owner AND c.last4=:last4",MockCard.class)
                .setParameter("owner",owner).setParameter("last4",last4).getResultList().stream().findFirst().orElse(null);
        if(old!=null && old.isActive()) throw new Problem("Thẻ giả lập này đã được liên kết.");
        boolean preferred=cards(owner).isEmpty();
        if(old!=null){old.relink(bank,name,expiry,preferred); return old;}
        MockCard card=new MockCard(owner,last4,bank,name,expiry,preferred);
        em.persist(card);
        em.flush();
        return card;
    }
    private MockTransaction movement(MockCard card,String orderId,String request,String kind,long delta) {
        long before=card.getBalance(), after=Math.addExact(before,delta);
        if(after<0) throw new Problem("Số dư giả lập không đủ. Vui lòng nạp thêm tiền hoặc chọn COD.");
        if("TOPUP".equals(kind) && after>MAX_BALANCE) throw new Problem("Số dư nạp vượt giới hạn 1 tỷ đồng giả lập.");
        card.setBalance(after);
        MockTransaction tx=new MockTransaction(card,orderId,request,kind,delta,before,after);
        em.persist(tx);
        return tx;
    }
    public MockCard addCard(String owner,String number,String bank,String holder,String expiry,long amount,String request) {
        lockOwner(owner); validateRequest(request);
        MockTransaction previous=findRequest(owner,request);
        if(previous!=null && "TOPUP".equals(previous.getKind()) && previous.getOrderId()==null)
            return ownedCard(owner,previous.getCardId(),true);
        if(previous!=null) throw new Problem("Mã yêu cầu đã được sử dụng.");
        MockCard card=link(owner,number,bank,holder,expiry);
        if(amount<0 || amount>MAX_TOPUP || (amount>0 && amount<1000)) throw new Problem("Số tiền nạp không hợp lệ.");
        // Record even a zero-funded link to make a retry safe.
        movement(card,null,request,"TOPUP",amount);
        return card;
    }
    public MockTransaction topUp(String owner,String cardId,long amount,String request) {
        lockOwner(owner); validateRequest(request);
        if(amount<1000 || amount>MAX_TOPUP) throw new Problem("Số tiền nạp không hợp lệ.");
        MockTransaction previous=findRequest(owner,request);
        if(previous!=null) {
            if(!"TOPUP".equals(previous.getKind()) || !cardId.equals(previous.getCardId()) || previous.getOrderId()!=null || previous.getAmount()!=amount)
                throw new Problem("Mã yêu cầu đã được sử dụng.");
            return previous;
        }
        return movement(ownedCard(owner,cardId,true),null,request,"TOPUP",amount);
    }
    public MockTransaction checkout(String owner,String cardId,String number,String bank,String holder,String expiry,long topup,long total,String request,String orderId) {
        lockOwner(owner); validateRequest(request);
        MockTransaction previous=findRequest(owner,request);
        if(previous!=null) throw new Problem("Yêu cầu đã được thanh toán. Vui lòng kiểm tra lịch sử đơn hàng.");
        if(total<0 || total>MAX_BALANCE || topup<0 || topup>MAX_TOPUP || (topup>0 && topup<1000)) throw new Problem("Số tiền thanh toán không hợp lệ.");
        MockCard card="new".equals(cardId)?link(owner,number,bank,holder,expiry):ownedCard(owner,cardId,true);
        if(YearMonth.parse(card.getExpiry()).isBefore(YearMonth.now())) throw new Problem("Thẻ giả lập đã hết hạn.");
        if(card.getBalance()+topup<total) throw new Problem("Số dư không đủ. Vui lòng nhập số tiền nạp phù hợp.");
        if(topup>0) movement(card,orderId,null,"TOPUP",topup);
        return movement(card,orderId,request,"PAYMENT",-total);
    }
    public void setDefault(String owner,String cardId) {
        lockOwner(owner);
        MockCard selected=ownedCard(owner,cardId,true);
        for(MockCard card:cards(owner)) card.setPreferred(false);
        // Flush before setting the next one, for the filtered unique index.
        em.flush(); selected.setPreferred(true);
    }
    public void unlink(String owner,String cardId) {
        lockOwner(owner);
        MockCard card=ownedCard(owner,cardId,true);
        if(card.getBalance()!=0) throw new Problem("Thẻ còn số dư giả lập; chưa thể gỡ liên kết.");
        long open=em.createQuery("SELECT COUNT(t) FROM TZMockTransaction t, Orders o WHERE t.cardId=:id AND t.kind='PAYMENT' AND t.orderId=o.orderId AND o.orderStatus NOT IN ('Completed','Cancelled')",Long.class)
                .setParameter("id",cardId).getSingleResult();
        if(open>0) throw new Problem("Thẻ còn đơn hàng đang xử lý.");
        card.setActive(false); card.setPreferred(false); em.flush();
        List<MockCard> remaining=cards(owner);
        if(!remaining.isEmpty() && remaining.stream().noneMatch(MockCard::isPreferred)) remaining.get(0).setPreferred(true);
    }
    public MockTransaction refund(String orderId) {
        List<MockTransaction> payments=em.createQuery("SELECT t FROM TZMockTransaction t WHERE t.orderId=:order AND t.kind='PAYMENT'",MockTransaction.class)
                .setParameter("order",orderId).getResultList();
        if(payments.isEmpty()) return null;
        MockTransaction paid=payments.get(0);
        Accounts account=em.find(Accounts.class,paid.getAccountId(),LockModeType.PESSIMISTIC_WRITE);
        if(account==null) throw new Problem("Không tìm thấy tài khoản để hoàn tiền.");
        List<MockTransaction> refunds=em.createQuery("SELECT t FROM TZMockTransaction t WHERE t.orderId=:order AND t.kind='REFUND'",MockTransaction.class)
                .setParameter("order",orderId).getResultList();
        if(!refunds.isEmpty()) return refunds.get(0);
        return movement(ownedCard(paid.getAccountId(),paid.getCardId(),false),orderId,null,"REFUND",-paid.getAmount());
    }
}
