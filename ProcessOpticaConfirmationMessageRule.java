/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import java.util.ArrayList;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessOpticaConfirmationMessageRule
/*    */   extends ProcessMessageAbstractRule
/*    */ {
/*    */   static Class array$B;
/*    */   
/*    */   protected String doIt(Context context) {
/* 18 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/* 19 */       .mandatory("transaction", TicketLiverpool.class);
/*    */     
/* 21 */     if (context.get("vtolStoreResponse") == null) {
/* 22 */       logger.debug("ProcessOpticaConfirmationMessageRule-VTOL_STORE_RESPONSE null");
/* 23 */       return null;
/*    */     } 
/*    */ 
/*    */     
/* 27 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */ 
/*    */     
/* 30 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/*    */ 
/*    */     
/* 33 */     int responseCode = getResponseCode(response);
/*    */ 
/*    */     
/* 36 */     String responseMessage = getResponseValue(response);
/*    */     
/* 38 */     if (responseCode != 1 && responseCode != 9 && 
/* 39 */       ticket != null) {
/* 40 */       String account = "";
/* 41 */       if (ticket.getOpticaAccountNumber() != null) {
/* 42 */         account = ticket.getOpticaAccountNumber();
/*    */       }
/* 44 */       ProcessMessageAbstractRule.messageErrorResponse(ticket, response, responseMessage, account, context);
/*    */     } 
/*    */ 
/*    */     
/* 48 */     if (responseCode != 1) {
/* 49 */       context.put("somsReverse", Boolean.TRUE);
/* 50 */       if (responseCode == 9) {
/* 51 */         throw BcBusinessExceptionFactory.create(11012);
/*    */       }
/* 53 */       ArrayList resp = new ArrayList();
/* 54 */       resp.add(new Integer(responseCode));
/* 55 */       resp.add(new String(responseMessage));
/* 56 */       throw BcBusinessExceptionFactory.create(11013, resp.toArray());
/*    */     } 
/*    */ 
/*    */     
/* 60 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessOpticaConfirmationMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */