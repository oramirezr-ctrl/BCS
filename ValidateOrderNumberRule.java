/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.operations.exceptions.BcBusinessException;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateOrderNumberRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*     */   protected String doIt(Context context) {
/*  24 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/*  26 */     TransactionSubtype subtype = (TransactionSubtype)context.get("transactionSubtype");
/*     */     
/*  28 */     if (subtype != TransactionSubtypeLiverpool.SALE_OMNICANAL && context.get("tipoOMS") != null) {
/*  29 */       Integer tipoOms = null;
/*     */       
/*  31 */       if (context.get("tipoOMS") instanceof Integer) {
/*  32 */         tipoOms = (Integer)context.get("tipoOMS");
/*  33 */       } else if (context.get("tipoOMS") instanceof String) {
/*  34 */         tipoOms = new Integer((String)context.get("tipoOMS"));
/*     */       } 
/*     */ 
/*     */       
/*  38 */       if (tipoOms != null && (tipoOms.intValue() == Integer.valueOf("0").intValue() || subtype == TransactionSubtypeLiverpool.REFUND_MARKETPLACE_TRANSACTION || subtype == TransactionSubtypeLiverpool.REFUND_GIFTS_PLAN)) {
/*  39 */         createOrderNumberFieldRequired(session, context);
/*     */       }
/*     */     } 
/*  42 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void createOrderNumberFieldRequired(OperatorSession session, Context context) {
/*  53 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*     */     try {
/*  56 */       Object tipoOmsRaw = context.get("tipoOMS");
/*  57 */       String tipoOms = (tipoOmsRaw != null) ? String.valueOf(tipoOmsRaw) : "";
/*  58 */       TransactionSubtype subtype = (TransactionSubtype)context.get("transactionSubtype");
/*     */ 
/*     */       
/*  61 */       String orderNumber = context.getString("refundOriginalTrxOrderNumber");
/*     */ 
/*     */       
/*  64 */       if ((orderNumber == null || orderNumber.trim().length() == 0) && "3"
/*  65 */         .equals(tipoOms) && TransactionSubtypeLiverpool.REFUND_OMS
/*  66 */         .equals(subtype)) {
/*  67 */         orderNumber = context.getString("numeroPedido");
/*     */       }
/*  69 */       else if (subtype == TransactionSubtypeLiverpool.REFUND_MARKETPLACE_TRANSACTION) {
/*  70 */         orderNumber = context.getString("numeroPedido");
/*     */       } 
/*     */       
/*  73 */       if (orderNumber == null || orderNumber.trim().length() == 0) {
/*  74 */         FieldLiverpoolRequest _fieldRequest = new FieldLiverpoolRequest("refundOriginalTrxOrderNumber", "alphanumeric", "", "labelRefundOriginalTrxOrderNumber");
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */         
/*  80 */         session.addFieldRequest((FieldRequest)_fieldRequest);
/*  81 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */       } 
/*     */       
/*  84 */       orderNumber = orderNumber.toUpperCase();
/*  85 */       context.put("refundOriginalTrxOrderNumber", orderNumber);
/*  86 */       context.put("numeroPedido", orderNumber);
/*     */       
/*  88 */       validateOrderNumber(orderNumber, ticket);
/*     */       
/*  90 */       if (ticket.getNumeroOrdenVenta() == null) {
/*  91 */         ticket.setNumeroOrdenVenta(orderNumber);
/*     */       }
/*     */     }
/*  94 */     catch (BcBusinessException bce) {
/*  95 */       context.put("refundOriginalTrxOrderNumber", null);
/*  96 */       throw bce;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private String validateOrderNumber(String orderNumber, TicketLiverpool ticket) {
/* 104 */     if (!StringUtils.isAlphanumeric(orderNumber) || (orderNumber.length() != 9 && orderNumber.length() != 10)) {
/* 105 */       throw BcBusinessExceptionFactory.create(11020, new Object[0]);
/*     */     }
/* 107 */     String ReturnOrder = String.valueOf(orderNumber.charAt(0));
/* 108 */     if (ReturnOrder != null && ReturnOrder.equalsIgnoreCase("Y")) {
/* 109 */       ticket.setReturnOrder(ReturnOrder.toUpperCase());
/*     */     }
/* 111 */     return orderNumber;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\ValidateOrderNumberRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */