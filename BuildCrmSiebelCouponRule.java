/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.coupon;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.CrmResponseEicConsulta;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponLoyalty;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponSiebel;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.DilisaCoupon;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class BuildCrmSiebelCouponRule
/*     */   extends AbstractBuildCrmCouponRule
/*     */ {
/*     */   protected String doIt(Context context) {
/*  31 */     (new ContextAssertions(context)).optional("transaction", TicketLiverpool.class)
/*  32 */       .optional("crmResponseEicConsulta", List.class)
/*  33 */       .optional("userCrmSiebel", String.class);
/*     */     
/*  35 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*  36 */     List listaResponseEic = (List)context.get("crmResponseEicConsulta");
/*  37 */     List crmCouponsList = new ArrayList();
/*     */     
/*  39 */     if (ticketLiverpool != null) {
/*  40 */       StoreLiverpoolOptions so = (StoreLiverpoolOptions)context.get("storeOptions");
/*  41 */       DilisaCoupon dilisaCoupon = getDilisaCoupon(ticketLiverpool, so);
/*  42 */       if (ticketLiverpool.getCrmSiebelPromotions() != null && ticketLiverpool
/*  43 */         .getCrmSiebelPromotions().size() > 0) {
/*  44 */         Iterator iCrmIterator = ticketLiverpool.getCrmSiebelPromotions().iterator();
/*  45 */         while (iCrmIterator.hasNext()) {
/*  46 */           CrmCouponSiebel crmCouponSiebel = iCrmIterator.next();
/*  47 */           if (crmCouponSiebel.getIdOferta() != null && crmCouponSiebel.getIdOferta().trim().length() > 0 && 
/*  48 */             !crmCouponSiebel.getIdOferta().equals("0") && 
/*  49 */             listaResponseEic != null) {
/*  50 */             Iterator i = listaResponseEic.iterator();
/*  51 */             while (i.hasNext()) {
/*  52 */               CrmResponseEicConsulta crmResponseEicConsulta = i.next();
/*  53 */               String idOferta = crmResponseEicConsulta.getIdOferta();
/*  54 */               if (idOferta != null && idOferta.equals(crmCouponSiebel.getIdOferta())) {
/*  55 */                 crmCouponSiebel.setCrmResponseEicConsulta(crmResponseEicConsulta);
/*  56 */                 String contacto = StringUtils.leftPad(crmResponseEicConsulta.getIdContacto(), 8, "0");
/*     */                 
/*  58 */                 String campaña = StringUtils.leftPad(crmResponseEicConsulta.getIdCampana(), 7, "0");
/*  59 */                 String tratamiento = StringUtils.leftPad(crmResponseEicConsulta.getIdTratamiento(), 7, "0");
/*     */ 
/*     */                 
/*  62 */                 String coupon = Util.agregarDigitoStringCRM(contacto + campaña + 
/*  63 */                     StringUtils.leftPad(idOferta, 7, "0") + tratamiento);
/*  64 */                 String barCode = Util.convertirCodigoCrmSiebelAlphaNumerico(coupon);
/*  65 */                 crmCouponSiebel.setCupon(coupon);
/*  66 */                 crmCouponSiebel.setCouponBarCode(barCode);
/*     */               } 
/*     */             } 
/*     */           } 
/*     */           
/*  71 */           ticketLiverpool.setCouponName(dilisaCoupon.getName());
/*  72 */           ticketLiverpool.setCouponCustomer(true);
/*  73 */           crmCouponSiebel.setUserCuponCrmSiebel((String)context.get("userCrmSiebel"));
/*  74 */           crmCouponsList.add(crmCouponSiebel);
/*     */         } 
/*  76 */         ticketLiverpool.setCrmSiebelPromotions(crmCouponsList);
/*     */       } 
/*  78 */       crmCouponsList = new ArrayList();
/*     */       
/*  80 */       if (ticketLiverpool.getCrmLoyaltyPromotions() != null && ticketLiverpool
/*  81 */         .getCrmLoyaltyPromotions().size() > 0) {
/*  82 */         Iterator iCrmIterator = ticketLiverpool.getCrmLoyaltyPromotions().iterator();
/*  83 */         while (iCrmIterator.hasNext()) {
/*  84 */           CrmCouponLoyalty crmCouponLoyalty = iCrmIterator.next();
/*     */           
/*  86 */           if (crmCouponLoyalty.getProductNumber() != null && crmCouponLoyalty
/*  87 */             .getProductNumber().trim().length() > 0 && 
/*  88 */             !crmCouponLoyalty.getProductNumber().equals("0") && 
/*  89 */             listaResponseEic != null) {
/*  90 */             Iterator i = listaResponseEic.iterator();
/*  91 */             while (i.hasNext()) {
/*  92 */               CrmResponseEicConsulta crmResponseEicConsulta = i.next();
/*  93 */               String productNumber = crmResponseEicConsulta.getProductNumber();
/*  94 */               if (productNumber != null && productNumber
/*  95 */                 .equals(crmCouponLoyalty.getProductNumber())) {
/*  96 */                 crmCouponLoyalty.setCrmResponseEicConsulta(crmResponseEicConsulta);
/*  97 */                 String memberNumber = StringUtils.leftPad(crmResponseEicConsulta.getMemberNumber(), 8, "0");
/*     */ 
/*     */                 
/* 100 */                 String originOrderNumber = StringUtils.leftPad(crmResponseEicConsulta.getOriginOrderNumber(), 4, "0");
/*     */                 
/* 102 */                 String voucherNumber = StringUtils.leftPad(crmResponseEicConsulta.getVoucherNumber(), 7, "0");
/*     */                 
/* 104 */                 String coupon = Util.agregarDigitoStringCRM(memberNumber + originOrderNumber + 
/* 105 */                     StringUtils.leftPad(productNumber, 7, "0") + voucherNumber);
/* 106 */                 String barCode = Util.convertirCodigoCrmLoyaltyAlphaNumerico(coupon);
/* 107 */                 crmCouponLoyalty.setCupon(coupon);
/* 108 */                 crmCouponLoyalty.setCouponBarCode(barCode);
/*     */               } 
/*     */             } 
/*     */           } 
/*     */           
/* 113 */           crmCouponLoyalty.setUserCuponCrmLoyalty((String)context.get("userCrmSiebel"));
/* 114 */           ticketLiverpool.setCouponName(dilisaCoupon.getName());
/* 115 */           ticketLiverpool.setCouponCustomer(true);
/* 116 */           crmCouponsList.add(crmCouponLoyalty);
/*     */         } 
/* 118 */         ticketLiverpool.setCrmLoyaltyPromotions(crmCouponsList);
/*     */       } 
/*     */     } 
/*     */     
/* 122 */     return null;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\coupon\BuildCrmSiebelCouponRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */