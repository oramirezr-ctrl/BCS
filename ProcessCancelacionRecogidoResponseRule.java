/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import java.util.ArrayList;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessCancelacionRecogidoResponseRule
/*    */   extends ProcessMessageAbstractRule
/*    */ {
/*    */   static Class array$B;
/*    */   
/*    */   protected String doIt(Context context) {
/* 21 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/* 22 */       .mandatory("transaction", TicketLiverpool.class)
/* 23 */       .mandatory("transactionSubtype", TransactionSubtype.class);
/*    */     
/* 25 */     if (context.get("vtolStoreResponse") == null) {
/* 26 */       logger.debug("ProcessCancelacionRecogidoResponseRule-VTOL_STORE_RESPONSE null");
/* 27 */       return null;
/*    */     } 
/*    */ 
/*    */     
/* 31 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */ 
/*    */     
/* 34 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/*    */ 
/*    */     
/* 37 */     int responseCode = getResponseCode(response);
/*    */ 
/*    */     
/* 40 */     String responseMessage = getResponseValue(response);
/*    */     
/* 42 */     if (responseCode != 1 && responseCode != 9 && 
/* 43 */       ticket != null) {
/* 44 */       String account = "";
/* 45 */       if (ticket.getSomsOrder().getSomsAccountNumber() != null) {
/* 46 */         account = ticket.getSomsOrder().getSomsAccountNumber();
/*    */       }
/* 48 */       ProcessMessageAbstractRule.messageErrorResponse(ticket, response, responseMessage, account, context);
/*    */     } 
/*    */ 
/*    */     
/* 52 */     if (responseCode != 1) {
/* 53 */       if (responseCode == 9) {
/* 54 */         throw BcBusinessExceptionFactory.create(11012);
/*    */       }
/* 56 */       ArrayList resp = new ArrayList();
/* 57 */       resp.add(new Integer(responseCode));
/* 58 */       resp.add(new String(responseMessage));
/* 59 */       throw BcBusinessExceptionFactory.create(11013, resp.toArray());
/*    */     } 
/* 61 */     if (responseCode == 1) {
/* 62 */       byte[] transactions = getResponseSubArray(response, 67, 14);
/*    */       
/* 64 */       String responseString = getStringPackedResponseValue(transactions, 0, transactions.length);
/* 65 */       context.put("firstNumTrxCancel", StringUtils.left(responseString, 4));
/* 66 */       context.put("firstAmountTrxCancel", StringUtils.mid(responseString, 4, 10));
/* 67 */       context.put("secondNumTrxCancel", StringUtils.mid(responseString, 14, 4));
/* 68 */       context.put("secondAmountTrxCancel", StringUtils.right(responseString, 10));
/*    */     } 
/* 70 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessCancelacionRecogidoResponseRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */