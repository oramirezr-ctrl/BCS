/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.monedero;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.ItemTicket;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.promo.ResponseLineLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import java.util.ArrayList;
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
/*     */ public class ValidateDataWalletOperationRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*     */   protected String doIt(Context context) {
/*  33 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     
/*  35 */     if (slo.isElectronicWallet()) {
/*  36 */       Boolean promoWallet = context.getBoolean("promoWallet", Boolean.FALSE);
/*  37 */       if (promoWallet.booleanValue()) {
/*  38 */         validateDataWallet(context);
/*     */       }
/*     */     } 
/*     */     
/*  42 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   private void validateDataWallet(Context context) {
/*  47 */     validateLoyaltyType(context);
/*     */     
/*  49 */     validateLoyaltyValue(context);
/*     */     
/*  51 */     validateDisplayMSJ(context);
/*     */     
/*  53 */     validateTlogMessage(context);
/*     */     
/*  55 */     createBenefitPromo(context);
/*     */   }
/*     */ 
/*     */   
/*     */   private void validateDisplayMSJ(Context context) {
/*  60 */     String displayMSJ = (String)context.get("displayMSJ");
/*     */     
/*     */     try {
/*  63 */       (new ContextAssertions(context)).optional("displayMSJ", String.class);
/*  64 */     } catch (Exception e) {
/*  65 */       List fieldRequests = new ArrayList();
/*  66 */       fieldRequests.add(new FieldLiverpoolRequest("displayMSJ", "alphanumeric", "displayMSJ", "labelDisplayMSJTitle"));
/*     */ 
/*     */       
/*  69 */       throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */     } 
/*     */     
/*  72 */     if (StringUtils.isEmpty(displayMSJ)) {
/*  73 */       throw BcBusinessExceptionFactory.create(11412);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   private void validateLoyaltyValue(Context context) {
/*  79 */     DecimalNumber loyaltyValue = (DecimalNumber)context.get("loyaltyValue");
/*     */     
/*     */     try {
/*  82 */       (new ContextAssertions(context)).mandatory("loyaltyValue", DecimalNumber.class);
/*  83 */     } catch (Exception e) {
/*  84 */       List fieldRequests = new ArrayList();
/*  85 */       fieldRequests.add(new FieldLiverpoolRequest("loyaltyValue", ConstantsLiverpool.TYPE_DECIMAL_LIVERPOOL, "loyaltyValue", "labelLoyaltyValueTitle"));
/*     */ 
/*     */       
/*  88 */       throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */     } 
/*     */     
/*  91 */     if (loyaltyValue.lessOrEqual(DecimalNumber.ZERO)) {
/*  92 */       throw BcBusinessExceptionFactory.create(11414);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   private void validateLoyaltyType(Context context) {
/*  98 */     Integer loyaltyType = (Integer)context.get("loyaltyType");
/*     */     
/*     */     try {
/* 101 */       (new ContextAssertions(context)).mandatory("loyaltyType", Integer.class);
/* 102 */     } catch (Exception e) {
/* 103 */       List fieldRequests = new ArrayList();
/* 104 */       fieldRequests.add(new FieldLiverpoolRequest("loyaltyType", ConstantsLiverpool.TYPE_DECIMAL_LIVERPOOL, "loyaltyType", "labelLoyaltyValueTitle"));
/*     */ 
/*     */       
/* 107 */       throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */     } 
/*     */     
/* 110 */     if (loyaltyType.intValue() < 1 || loyaltyType.intValue() > 2) {
/* 111 */       throw BcBusinessExceptionFactory.create(11416);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   private void validateTlogMessage(Context context) {
/* 117 */     String tlogMessage = context.getString("tlogMessage");
/*     */     
/*     */     try {
/* 120 */       (new ContextAssertions(context)).mandatory("tlogMessage", String.class);
/* 121 */     } catch (Exception e) {
/* 122 */       List fieldRequests = new ArrayList();
/* 123 */       fieldRequests.add(new FieldLiverpoolRequest("tlogMessage", "alphanumeric", "tlogMessage", "labelTlogMessageTitle"));
/*     */ 
/*     */       
/* 126 */       throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */     } 
/*     */     
/* 129 */     if (StringUtils.isEmpty(tlogMessage)) {
/* 130 */       throw BcBusinessExceptionFactory.create(11415);
/*     */     }
/*     */   }
/*     */   
/*     */   private void createBenefitPromo(Context context) {
/* 135 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/* 136 */     ItemTicket itemTicket = (ItemTicket)context.get("itemTicket");
/* 137 */     Benefit benefit = new Benefit();
/* 138 */     Integer loyaltyType = (Integer)context.get("loyaltyType");
/* 139 */     DecimalNumber loyaltyValue = (DecimalNumber)context.get("loyaltyValue");
/* 140 */     benefit.setAttributes(new ArrayList());
/* 141 */     if (loyaltyType.intValue() == 1) {
/* 142 */       benefit.setBenefitType("LoyaltyBenefit");
/* 143 */       benefit.getAttributes().add(new Attribute("value", loyaltyValue.toString()));
/* 144 */       List appliedLines = new ArrayList();
/* 145 */       ResponseLineLiverpool responseLine = new ResponseLineLiverpool();
/* 146 */       int sequence = itemTicket.getSequenceNumber().intValue();
/* 147 */       itemTicket.setPromoSequence(sequence);
/* 148 */       responseLine.setSequence(sequence);
/* 149 */       responseLine.addAttributeValueByName("points", loyaltyValue.toString());
/* 150 */       appliedLines.add(responseLine);
/* 151 */       benefit.setAppliedLines(appliedLines);
/*     */     } else {
/* 153 */       benefit.setBenefitType("FactorLoyaltyBenefit");
/* 154 */       benefit.getAttributes().add(new Attribute("factor", loyaltyValue.toString()));
/*     */     } 
/*     */     
/* 157 */     benefit.setOrder(new Integer(1));
/* 158 */     benefit.getAttributes().add(new Attribute("type", "Monedero"));
/* 159 */     benefit.getAttributes().add(new Attribute("displayMessage", context.getString("displayMSJ")));
/* 160 */     benefit.getAttributes().add(new Attribute("TLOGMessage", context.getString("tlogMessage")));
/* 161 */     if (context.get("tlogMessageCRM3") != null) {
/* 162 */       benefit.getAttributes().add(new Attribute("tlogMessageCRM3", context.getString("tlogMessageCRM3")));
/*     */     }
/* 164 */     itemTicket.getLoyaltyBenefits().add(benefit);
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\monedero\ValidateDataWalletOperationRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */