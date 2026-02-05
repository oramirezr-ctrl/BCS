/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.configuration.StoreTenderConfig;
/*     */ import com.synthesis.bridge.bcore.entities.configuration.TerminalTenderConfig;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalTenderConfigLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateTransactionTenderAllowedRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*     */   protected String doIt(Context context) {
/*  32 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/*  33 */       .mandatory("terminalTenderConfig", TerminalTenderConfig.class)
/*  34 */       .optional("tenderConfig", StoreTenderConfig.class);
/*     */     
/*  36 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */     
/*  39 */     TerminalTenderConfigLiverpool tenderConfig = (TerminalTenderConfigLiverpool)context.get("terminalTenderConfig");
/*     */     
/*  41 */     if (Util.isMonederoVUE(ticket.getMonederoElectronicoEmision()) && 
/*  42 */       !tenderConfig.getGsaId().equals(ConstantsLiverpoolModel.TenderConstants.VALE_MONEDERO_GSA)) {
/*  43 */       throw BcBusinessExceptionFactory.create(11124);
/*     */     }
/*     */ 
/*     */     
/*  47 */     TransactionSubtype type = ticket.getType();
/*  48 */     TransactionSubtype additional = ticket.getAdditionalSubType();
/*     */     
/*  50 */     if (!tenderConfig.getGsaId().equals(ConstantsLiverpoolModel.TenderConstants.CARD_TENDER_GSA) && additional
/*  51 */       .is(TransactionSubtypeLiverpool.DISPOSICION_EFECTIVO)) {
/*  52 */       throw BcBusinessExceptionFactory.create(11124);
/*     */     }
/*     */     
/*  55 */     if (tenderConfig.getGsaId().equals(ConstantsLiverpoolModel.TenderConstants.COUPON_GSA) && additional
/*  56 */       .is(TransactionSubtypeLiverpool.ASSURANCES_SALE)) {
/*  57 */       throw BcBusinessExceptionFactory.create(11124);
/*     */     }
/*     */ 
/*     */     
/*  61 */     if (tenderConfig.getGsaId().equals(ConstantsLiverpoolModel.TenderConstants.CASH_TENDER_GSA) || tenderConfig
/*  62 */       .getGsaId().equals(ConstantsLiverpoolModel.TenderConstants.DOLAR_TENDER_GSA) || tenderConfig
/*  63 */       .getGsaId().equals(ConstantsLiverpoolModel.TenderConstants.QUETZALES_GSA) || tenderConfig
/*  64 */       .getGsaId().equals(ConstantsLiverpoolModel.TenderConstants.EUROS_GSA) || tenderConfig
/*  65 */       .getGsaId().equals(ConstantsLiverpoolModel.TenderConstants.DOLAR_BELICEÑO_GSA) || tenderConfig
/*  66 */       .getGsaId().equals(ConstantsLiverpoolModel.TenderConstants.DOLAR_CANADIENSE_GSA)) {
/*  67 */       if (tenderConfig.getGsaId().equals(ConstantsLiverpoolModel.TenderConstants.DOLAR_TENDER_GSA) && (additional
/*  68 */         .is(TransactionSubtypeLiverpool.SALE_MONEDERO) || additional
/*  69 */         .is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS))) {
/*  70 */         throw BcBusinessExceptionFactory.create(11124);
/*     */       }
/*     */       
/*  73 */       if ((type.is(TransactionSubtype.RETURN) || additional.is(TransactionSubtypeLiverpool.SALE_VW)) && !ticket.isCashBack()) {
/*  74 */         throw BcBusinessExceptionFactory.create(11124);
/*     */       }
/*     */       
/*  77 */       if (context.getBool("isConfirmAmount")) {
/*  78 */         OperatorSession session = (OperatorSession)context.get("session");
/*     */         try {
/*  80 */           (new ContextAssertions(context)).mandatory("confirmAmount", Boolean.class);
/*  81 */         } catch (Exception e) {
/*     */           
/*  83 */           FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("confirmAmount", "boolean");
/*     */           
/*  85 */           session.addFieldRequest((FieldRequest)fieldRequest);
/*  86 */           throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */         } 
/*     */       } 
/*  89 */     } else if (tenderConfig.getId().equals(ConstantsLiverpoolModel.TenderConstants.REGALO_ABIERTO)) {
/*  90 */       if (!additional.is(TransactionSubtypeLiverpool.SALE_GIFTS_PLAN)) {
/*  91 */         throw BcBusinessExceptionFactory.create(11124);
/*     */       }
/*  93 */     } else if (tenderConfig.getGsaId().equals(ConstantsLiverpoolModel.TenderConstants.VALE_MONEDERO_GSA)) {
/*  94 */       if (additional.is(TransactionSubtypeLiverpool.SALE_VW) || additional
/*  95 */         .is(TransactionSubtypeLiverpool.SALE_INSTITUTIONAL) || additional
/*  96 */         .is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_TOTAL_CARD) || additional
/*  97 */         .is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_SEGMENT_CARD)) {
/*  98 */         throw BcBusinessExceptionFactory.create(11124);
/*     */       }
/*     */ 
/*     */       
/* 102 */       if ((additional.is(TransactionSubtypeLiverpool.PAYMENT_TOTAL_CARD) || additional
/* 103 */         .is(TransactionSubtypeLiverpool.PAYMENT_SEGMENT_CARD)) && ticket != null && ticket
/* 104 */         .getInputDTO() != null && (ticket
/* 105 */         .getInputDTO().getIsEmployeeDilisa() == null || !ticket.getInputDTO().getIsEmployeeDilisa().booleanValue())) {
/* 106 */         throw BcBusinessExceptionFactory.create(11124);
/*     */       }
/*     */     } 
/*     */ 
/*     */     
/* 111 */     return null;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateTransactionTenderAllowedRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */