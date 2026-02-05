/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.daos.IRechargePhoneDescriptorDAO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import java.util.ArrayList;
/*    */ import java.util.List;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessRechargePhoneMessageRule
/*    */   extends ProcessMessageAbstractRule
/*    */ {
/*    */   static Class array$B;
/*    */   
/*    */   protected String doIt(Context context) {
/* 22 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/* 23 */       .mandatory("transaction", TicketLiverpool.class);
/*    */     
/* 25 */     if (context.get("vtolStoreResponse") == null) {
/* 26 */       logger.debug("ProcessRechargePhoneMessageRule-VTOL_STORE_RESPONSE null");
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
/* 41 */     if (responseCode != 1 && responseCode != 9 && 
/* 42 */       ticket != null && 
/* 43 */       ticket.getItems().size() == 1) {
/* 44 */       ItemTicketLiverpool itemTicket = ticket.getItems().get(0);
/* 45 */       ProcessMessageAbstractRule.messageErrorResponse(ticket, response, responseMessage, itemTicket
/* 46 */           .getItem().getInternalCode(), context);
/*    */     } 
/*    */ 
/*    */     
/* 50 */     if (responseCode != 1) {
/* 51 */       if (responseCode == 9) {
/* 52 */         throw BcBusinessExceptionFactory.create(11012);
/*    */       }
/* 54 */       ArrayList resp = new ArrayList();
/* 55 */       resp.add(new Integer(responseCode));
/* 56 */       resp.add(responseMessage);
/* 57 */       throw BcBusinessExceptionFactory.create(11013, resp.toArray());
/*    */     } 
/* 59 */     if (responseCode == 1) {
/* 60 */       IRechargePhoneDescriptorDAO prepaymentPlanDao = (IRechargePhoneDescriptorDAO)DaoFactory.create(IRechargePhoneDescriptorDAO.class);
/* 61 */       this; byte[] subStringMessage = getResponseSubArray(response);
/*    */ 
/*    */ 
/*    */ 
/*    */       
/* 66 */       String confirmationID = getValue(subStringMessage, 3, 8);
/*    */       
/* 68 */       int prepaymentPlan = getPackedResponseValue(response, 67, 1);
/* 69 */       if (ticket != null) {
/* 70 */         ticket.setConfirmationId(confirmationID);
/*    */ 
/*    */         
/* 73 */         List descriptors = null;
/*    */         try {
/* 75 */           descriptors = prepaymentPlanDao.getDescriptors(prepaymentPlan);
/* 76 */           if (descriptors != null) {
/* 77 */             ticket.setDescriptors(descriptors);
/*    */           }
/* 79 */         } catch (Exception e) {
/* 80 */           logger.error("Error obteniendo los descriptores del plan de Tiempo Aire." + e, e);
/*    */         } 
/*    */       } 
/*    */     } 
/* 84 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessRechargePhoneMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */