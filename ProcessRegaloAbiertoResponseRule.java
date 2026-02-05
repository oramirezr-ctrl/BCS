/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.daos.IGiftPlanEventDAO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.GiftPlanType;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import java.util.ArrayList;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessRegaloAbiertoResponseRule
/*    */   extends ProcessMessageAbstractRule
/*    */ {
/*    */   static Class array$B;
/*    */   
/*    */   public String doIt(Context context) {
/* 29 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/* 30 */       .mandatory("transaction", TicketLiverpool.class);
/*    */     
/* 32 */     if (context.get("vtolStoreResponse") == null) {
/* 33 */       logger.debug("ProcessRegaloAbiertoResponseRule-VTOL_STORE_RESPONSE null");
/* 34 */       return null;
/*    */     } 
/*    */     
/* 37 */     IGiftPlanEventDAO giftPlanDao = (IGiftPlanEventDAO)DaoFactory.create(IGiftPlanEventDAO.class);
/*    */ 
/*    */     
/* 40 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/*    */ 
/*    */     
/* 43 */     int responseCode = (new Integer(getResponseCode(response))).intValue();
/*    */     
/* 45 */     String responseMessage = getResponseValue(response);
/*    */     
/* 47 */     if (responseCode == 2 || responseCode == 9 || responseCode == 4 || responseCode == 7) {
/*    */       
/* 49 */       ArrayList resp = new ArrayList();
/* 50 */       resp.add(new Integer(responseCode));
/* 51 */       resp.add(new String(responseMessage));
/* 52 */       throw BcBusinessExceptionFactory.create(11013, resp.toArray());
/* 53 */     }  if (responseCode == 1) {
/*    */       try {
/* 55 */         TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */         
/* 57 */         int eventType = getPackedResponseValue(response, 98, 2);
/* 58 */         ticket.setEventType(new Integer(eventType));
/*    */         
/* 60 */         GiftPlanType gpt = giftPlanDao.getGiftPlanTypeByEventType(eventType + "");
/* 61 */         if (ticket.getGiftsPlan() != null) {
/* 62 */           ticket.getGiftsPlan().setTypeEvent(new Integer(eventType));
/* 63 */           if (gpt != null) {
/* 64 */             ticket.getGiftsPlan().setTypeEventString(gpt.getEventDescription());
/*    */           } else {
/* 66 */             ticket.getGiftsPlan().setTypeEventString("");
/*    */           } 
/*    */         } 
/*    */ 
/*    */         
/*    */         try {
/* 72 */           ticket.setEventNumber(
/* 73 */               Integer.valueOf(String.valueOf(getPackedResponseValue(response, 100, 4))));
/* 74 */         } catch (Exception e) {
/* 75 */           logger.error("Error:" + e, e);
/*    */         } 
/*    */ 
/*    */         
/* 79 */         this; String numero = getStringPackedResponseValue(response, 14, 12);
/* 80 */         String nme = numero.substring(numero.length() - 13, numero.length());
/* 81 */         context.put("account", nme);
/* 82 */         context.put("accountType", ConstantsLiverpool.AccountType.MONEDERO_ELECTRONICO);
/* 83 */       } catch (Exception e) {
/* 84 */         throw BcBusinessExceptionFactory.create(51197);
/*    */       } 
/*    */     }
/*    */     
/* 88 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessRegaloAbiertoResponseRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */