/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import java.text.ParseException;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.Map;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ProcessOpticaMessageRule
/*     */   extends ProcessMessageAbstractRule
/*     */ {
/*     */   static Class array$B;
/*     */   
/*     */   protected String doIt(Context context) {
/*  24 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/*  25 */       .mandatory("transaction", TicketLiverpool.class)
/*  26 */       .mandatory("transactionSubtype", TransactionSubtype.class);
/*     */     
/*  28 */     if (context.get("vtolStoreResponse") == null) {
/*  29 */       logger.debug("ProcessOpticaMessageRule-VTOL_STORE_RESPONSE null");
/*  30 */       return null;
/*     */     } 
/*     */ 
/*     */     
/*  34 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */     
/*  37 */     TransactionSubtype subtype = ticket.getAdditionalSubType();
/*     */ 
/*     */     
/*  40 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/*     */ 
/*     */     
/*  43 */     int responseCode = getResponseCode(response);
/*     */ 
/*     */     
/*  46 */     String responseMessage = getResponseValue(response);
/*     */ 
/*     */     
/*  49 */     if (responseCode != 1 && responseCode != 9 && 
/*  50 */       ticket != null) {
/*  51 */       String account = "";
/*  52 */       if (ticket.getOpticaAccountNumber() != null) {
/*  53 */         account = ticket.getOpticaAccountNumber();
/*     */       }
/*  55 */       ProcessMessageAbstractRule.messageErrorResponse(ticket, response, responseMessage, account, context);
/*     */     } 
/*     */ 
/*     */     
/*  59 */     if (responseCode != 1) {
/*  60 */       throw BcBusinessExceptionFactory.create(11234, new String[] { responseCode + "", responseMessage });
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*  65 */     String authotizationCode = getAuthorizationCode(response);
/*     */     
/*  67 */     Integer articlesCount = new Integer(0);
/*     */     try {
/*  69 */       articlesCount = Integer.valueOf(getStringPackedResponseValue(response, 78, 1));
/*  70 */     } catch (NumberFormatException e) {
/*  71 */       logger.error(e);
/*     */     } 
/*     */     
/*  74 */     if (articlesCount.intValue() < 1) {
/*  75 */       throw BcBusinessExceptionFactory.create(11233);
/*     */     }
/*     */     
/*  78 */     if (subtype.is(TransactionSubtype.RETURN)) {
/*  79 */       Integer originalEmployeeNumber = Integer.valueOf(getStringPackedResponseValue(response, 74, 4));
/*  80 */       ticket.setRefundEmployee(originalEmployeeNumber.toString());
/*  81 */       context.put("refundOriginalEmployee", originalEmployeeNumber);
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/*     */     try {
/*  87 */       getItem(response, articlesCount.intValue(), context, ticket);
/*  88 */     } catch (Exception e) {
/*  89 */       throw BcBusinessExceptionFactory.create(11233);
/*     */     } 
/*     */     
/*  92 */     context.put("authorizationCode", authotizationCode);
/*  93 */     context.put("responseMessage", responseMessage);
/*     */     
/*  95 */     return null;
/*     */   }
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
/*     */   private void getItem(byte[] response, int articlesCount, Context context, TicketLiverpool ticket) throws ParseException {
/* 108 */     ArrayList itemList = new ArrayList();
/*     */ 
/*     */     
/* 111 */     TransactionSubtype subtype = ticket.getAdditionalSubType();
/*     */ 
/*     */ 
/*     */     
/* 115 */     int pos = 79;
/* 116 */     int itemSize = 14;
/*     */     
/* 118 */     SimpleDateFormat dateFormat = new SimpleDateFormat("ddMMyyyy");
/*     */     
/* 120 */     for (int i = 0; i < articlesCount; i++) {
/* 121 */       Map data = new HashMap();
/*     */       
/* 123 */       byte[] itemBytes = getResponseSubArray(response, pos, itemSize);
/*     */ 
/*     */       
/* 126 */       String code = getStringPackedResponseValue(itemBytes, 0, 5);
/*     */       
/* 128 */       String cantEntera = Integer.valueOf(getStringPackedResponseValue(itemBytes, 5, 2)).toString();
/* 129 */       String cantDecimal = getStringPackedResponseValue(itemBytes, 7, 1);
/* 130 */       Double cantidad = Double.valueOf(cantEntera + "." + cantDecimal);
/* 131 */       data.put("itemBarcode", code);
/* 132 */       data.put("itemQty", new DecimalNumber(cantidad.doubleValue()));
/*     */       
/* 134 */       if (subtype.is(TransactionSubtype.RETURN)) {
/*     */ 
/*     */         
/* 137 */         String price = getStringPackedResponseValue(itemBytes, 8, 5);
/* 138 */         DecimalNumber priceDn = new DecimalNumber(price);
/* 139 */         priceDn = priceDn.newScale();
/* 140 */         priceDn = priceDn.div(DecimalNumber.HUNDRED);
/* 141 */         data.put("itemPrice", priceDn);
/*     */       } else {
/*     */         
/* 144 */         String deliveryDate = getStringPackedResponseValue(itemBytes, 10, 4);
/* 145 */         data.put("opticaDeliveryDate", deliveryDate);
/*     */       } 
/* 147 */       itemList.add(data);
/* 148 */       pos += itemSize;
/*     */     } 
/* 150 */     context.put("itemDataList", itemList);
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessOpticaMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */