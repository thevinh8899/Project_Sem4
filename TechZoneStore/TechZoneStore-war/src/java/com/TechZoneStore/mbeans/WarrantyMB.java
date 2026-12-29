package com.TechZoneStore.mbeans;

import com.TechZoneStore.ebeans.ProductIMEI;
import com.TechZoneStore.ebeans.WarrantyTicket;
import com.TechZoneStore.sbeans.ProductIMEIFacadeLocal;
import com.TechZoneStore.sbeans.WarrantyTicketFacadeLocal;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Named("warrantyMB")
@ViewScoped
public class WarrantyMB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private ProductIMEIFacadeLocal productIMEIFacade;
    @EJB private WarrantyTicketFacadeLocal warrantyTicketFacade;

    private String searchImeiNumber;
    private ProductIMEI foundImei;
    private String issueDescription;

    public void lookupImei() {
        this.foundImei = null;
        if (searchImeiNumber == null || searchImeiNumber.isBlank()) {
            addMsg(FacesMessage.SEVERITY_WARN, "Vui lòng nhập mã IMEI/Serial cần tra cứu.");
            return;
        }
        String code = searchImeiNumber.trim();
        for (ProductIMEI item : productIMEIFacade.findAll()) {
            if (item.getImeiNumber() != null && item.getImeiNumber().equalsIgnoreCase(code)) {
                this.foundImei = item;
                break;
            }
        }
        if (this.foundImei == null) {
            addMsg(FacesMessage.SEVERITY_WARN, "Không tìm thấy thiết bị với mã IMEI: " + code);
        }
    }

    public boolean isUnderWarranty() {
        if (foundImei == null || foundImei.getWarrantyEndDate() == null) return false;
        return !new Date().after(foundImei.getWarrantyEndDate());
    }

    public void submitWarrantyTicket() {
        if (foundImei == null) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng tra cứu IMEI trước khi gửi yêu cầu bảo hành.");
            return;
        }
        if (issueDescription == null || issueDescription.isBlank()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Vui lòng mô tả tình trạng lỗi thiết bị.");
            return;
        }
        WarrantyTicket ticket = new WarrantyTicket();
        ticket.setTicketId("WT" + (System.currentTimeMillis() % 1000000L));
        ticket.setImeiId(foundImei);
        ticket.setWarrantyDescription(issueDescription.trim());
        ticket.setWarrantyStatus("Pending");
        ticket.setWarrantyFee(BigDecimal.ZERO);
        ticket.setReceivedDate(new Date());
        warrantyTicketFacade.create(ticket);

        foundImei.setImeiStatus("Warranty");
        productIMEIFacade.edit(foundImei);

        this.issueDescription = null;
        addMsg(FacesMessage.SEVERITY_INFO, "Đã gửi yêu cầu bảo hành thành công! Mã phiếu: " + ticket.getTicketId());
    }

    public List<WarrantyTicket> getTicketsForFoundImei() {
        if (foundImei == null) return List.of();
        return warrantyTicketFacade.findAll().stream()
                .filter(t -> t.getImeiId() != null && foundImei.getImeiId().equals(t.getImeiId().getImeiId()))
                .collect(Collectors.toList());
    }

    private void addMsg(FacesMessage.Severity sev, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, text, null));
    }

    public String getSearchImeiNumber() { return searchImeiNumber; }
    public void setSearchImeiNumber(String searchImeiNumber) { this.searchImeiNumber = searchImeiNumber; }
    public ProductIMEI getFoundImei() { return foundImei; }
    public String getIssueDescription() { return issueDescription; }
    public void setIssueDescription(String issueDescription) { this.issueDescription = issueDescription; }
}
