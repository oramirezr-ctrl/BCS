/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import java.util.ArrayList;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessCancelVtolStoreResponse
/*    */   extends ProcessMessageAbstractRule
/*    */ {
/*    */   protected String doIt(Context ctx) {
/* 21 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)ctx.get("transaction");
/* 22 */     byte[] response = (byte[])ctx.get("vtolStoreResponse");
/*    */     
/* 24 */     if (isCancelTrxOmsSoftLine(ticketLiverpool)) {
/* 25 */       return null;
/*    */     }
/*    */     
/* 28 */     if (response != null) {
/* 29 */       int responseCode = getResponseCode(response);
/* 30 */       String responseMessage = getResponseValue(response);
/* 31 */       if (responseCode != 1) {
/* 32 */         ArrayList resp = new ArrayList();
/* 33 */         String logMessage = "codigo de respuesta: " + responseCode + " mensaje: " + responseMessage;
/* 34 */         resp.add(new Integer(responseCode));
/* 35 */         resp.add(logMessage);
/* 36 */         if (isCancelTrxSomsOrder(ticketLiverpool)) {
/* 37 */           throw BcBusinessExceptionFactory.create(11513, resp.toArray());
/*    */         }
/* 39 */         throw BcBusinessExceptionFactory.create(11013, resp.toArray());
/*    */       } 
/*    */ 
/*    */ 
/*    */       
/* 44 */       String authorizationCode = getAuthorizationCode(response);
/* 45 */       if (authorizationCode != null && authorizationCode.length() > 0) {
/* 46 */         ctx.put("authorizationCode", authorizationCode.trim());
/*    */       } else {
/* 48 */         throw BcBusinessExceptionFactory.create(11012);
/*    */       } 
/*    */     } else {
/*    */       
/* 52 */       throw BcBusinessExceptionFactory.create(11012);
/*    */     } 
/* 54 */     return null;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   private static boolean isCancelTrxOmsSoftLine(TicketLiverpool ticketLiverpool) {
/* 64 */     return (ticketLiverpool != null && ticketLiverpool
/* 65 */       .isTrxOms() && ticketLiverpool
/* 66 */       .getNumberOrderSoftLine() != null);
/*    */   }
/*    */   
/*    */   private boolean isCancelTrxSomsOrder(TicketLiverpool ticketLiverpool) {
/* 70 */     return (ticketLiverpool != null && ticketLiverpool
/* 71 */       .getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION) && ticketLiverpool
/* 72 */       .getSomsOrder() != null && ticketLiverpool
/* 73 */       .getSomsOrder().getSomsAccountNumber() != null);
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessCancelVtolStoreResponse.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */