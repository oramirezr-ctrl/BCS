/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.i18n.Messages;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import java.util.ArrayList;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessSomsConfirmationMessageRule
/*    */   extends ProcessMessageAbstractRule
/*    */ {
/*    */   static Class array$B;
/*    */   
/*    */   protected String doIt(Context context) {
/* 20 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/* 21 */       .mandatory("transaction", TicketLiverpool.class);
/*    */     
/* 23 */     if (context.get("vtolStoreResponse") == null) {
/* 24 */       logger.debug("ProcessSomsConfirmationMessageRule-VTOL_STORE_RESPONSE null");
/* 25 */       return null;
/*    */     } 
/*    */ 
/*    */     
/* 29 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */ 
/*    */     
/* 32 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/*    */ 
/*    */     
/* 35 */     int responseCode = getResponseCode(response);
/*    */ 
/*    */     
/* 38 */     String responseMessage = getResponseValue(response);
/*    */     
/* 40 */     if (responseCode != 1 && responseCode != 9 && 
/* 41 */       ticket != null) {
/* 42 */       String account = "";
/* 43 */       if (ticket.getSomsOrder().getSomsAccountNumber() != null) {
/* 44 */         account = ticket.getSomsOrder().getSomsAccountNumber();
/*    */       }
/* 46 */       responseMessage = (responseMessage != null && !responseMessage.trim().equals("")) ? responseMessage : Messages.get("error.SOMS_CONFIRMATION_FAILED");
/* 47 */       ProcessMessageAbstractRule.messageErrorResponse(ticket, response, responseMessage, account, context);
/*    */     } 
/*    */ 
/*    */     
/* 51 */     if (responseCode != 1) {
/* 52 */       context.put("somsReverse", Boolean.TRUE);
/* 53 */       if (responseCode == 9) {
/* 54 */         throw BcBusinessExceptionFactory.create(11673, new String[] { "" });
/*    */       }
/* 56 */       responseMessage = (responseMessage != null && !responseMessage.trim().equals("")) ? responseMessage : "";
/* 57 */       ArrayList resp = new ArrayList();
/* 58 */       resp.add(new Integer(responseCode));
/* 59 */       resp.add(new String(responseMessage));
/* 60 */       throw BcBusinessExceptionFactory.create(11673, resp.toArray());
/*    */     } 
/* 62 */     if (responseCode == 1 && 
/* 63 */       ticket != null && ticket.getSomsOrder() != null && ticket.getSomsOrder().getSomsAccountNumber() != null && 
/* 64 */       ticket.getAdditionalSubType() != null && ticket
/* 65 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.REFUND_SOMS_LLEVA_DEVUELVE))
/*    */     {
/* 67 */       context.put("vtolStoreResponse", response);
/*    */     }
/*    */ 
/*    */ 
/*    */     
/* 72 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessSomsConfirmationMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */