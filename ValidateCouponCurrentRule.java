/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.coupon;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.AbstractCrmCoupon;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.CustomerCdpResponse;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ 
/*     */ 
/*     */ public class ValidateCouponCurrentRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*     */   protected String doIt(Context context) {
/*  22 */     (new ContextAssertions(context)).optional("itemEntryMethod", EntryMethodData.class)
/*  23 */       .mandatory("transaction", TicketLiverpool.class)
/*  24 */       .optional("itemBarcode", String.class);
/*     */     
/*  26 */     String couponBarcode = context.getString("itemBarcode");
/*  27 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  28 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     
/*  30 */     if (couponBarcode != null && ticket
/*  31 */       .getCrmRenditionCoupons() != null && ticket
/*  32 */       .getCrmRenditionCoupons().size() > 0)
/*     */     {
/*     */       
/*  35 */       if (validateNotConsumedBarcodeCoupon(ticket.getCrmRenditionCoupons(), couponBarcode)) {
/*  36 */         List warningListTmp = new ArrayList();
/*  37 */         if (context.get("warningList") != null) {
/*  38 */           warningListTmp = (List)context.get("warningList");
/*     */         }
/*     */ 
/*     */         
/*  42 */         Warning warning = new Warning();
/*  43 */         warning.setMessage(Messages.get("message.gravty.skuNoAplica"));
/*  44 */         warningListTmp.add(warning);
/*  45 */         context.put("warningList", warningListTmp);
/*     */       }
/*  47 */       else if (!ticket.hasGravityCustomer()) {
/*     */         
/*  49 */         if (context.get("correo_electronico") != null) {
/*  50 */           CustomerCdpResponse customerCdpResponse = new CustomerCdpResponse();
/*  51 */           customerCdpResponse.setGravtyCustomer(true);
/*  52 */           String customerEmail = (String)context.get("correo_electronico");
/*  53 */           customerCdpResponse.setCorreoElectronico(customerEmail);
/*     */           
/*  55 */           if (context.get("id_cliente") != null) {
/*  56 */             String idCliente = (String)context.get("id_cliente");
/*  57 */             customerCdpResponse.setIdCliente(idCliente);
/*     */           } 
/*  59 */           if (context.get("id_cliente_ticket_electronico") != null) {
/*  60 */             String idTicketE = (String)context.get("id_cliente_ticket_electronico");
/*  61 */             customerCdpResponse.setIdTicketElectronico(idTicketE);
/*     */           } 
/*  63 */           if (context.get("nombres") != null) {
/*  64 */             String nombre = (String)context.get("nombres");
/*  65 */             customerCdpResponse.setNombre(nombre);
/*     */           } 
/*     */           
/*  68 */           if (context.get("apellido_paterno") != null) {
/*  69 */             String apellidoPaterno = (String)context.get("apellido_paterno");
/*  70 */             customerCdpResponse.setApellidoPaterno(apellidoPaterno);
/*     */           } 
/*     */           
/*  73 */           if (context.get("apellido_materno") != null) {
/*  74 */             String apellidoMaterno = (String)context.get("apellido_materno");
/*  75 */             customerCdpResponse.setApellidoPaterno(apellidoMaterno);
/*     */           } 
/*     */           
/*  78 */           if (context.get("numero_celular") != null) {
/*  79 */             String numeroCelular = (String)context.get("numero_celular");
/*  80 */             customerCdpResponse.setNumerCelular(numeroCelular);
/*     */           } 
/*     */           
/*  83 */           if (context.get("id_atg") != null) {
/*  84 */             String idAtg = (String)context.get("id_atg");
/*  85 */             customerCdpResponse.setIdAtg(idAtg);
/*     */           } 
/*     */           
/*  88 */           if (context.get("id_mdm") != null) {
/*  89 */             String idMdm = (String)context.get("id_mdm");
/*  90 */             customerCdpResponse.setIdMdm(idMdm);
/*     */           } 
/*     */           
/*  93 */           ticket.setCustomerCdpResponse(customerCdpResponse);
/*     */         } 
/*     */       } 
/*     */     }
/*     */ 
/*     */     
/*  99 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean validateNotConsumedBarcodeCoupon(List crmRenditionCoupons, String couponBarcode) {
/* 109 */     Iterator i = crmRenditionCoupons.iterator();
/* 110 */     while (i.hasNext()) {
/* 111 */       AbstractCrmCoupon coupon = i.next();
/* 112 */       if (!coupon.isConsumed() && coupon
/* 113 */         .getCouponBarCode().equals(couponBarcode)) {
/* 114 */         return true;
/*     */       }
/*     */     } 
/* 117 */     return false;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\coupon\ValidateCouponCurrentRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */