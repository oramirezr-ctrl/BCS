/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.i18n.Messages;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*    */ import java.util.ArrayList;
/*    */ import java.util.List;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessVentaEmpleadoMessageRule
/*    */   extends ProcessMessageAbstractRule
/*    */ {
/*    */   static Class array$B;
/*    */   
/*    */   protected String doIt(Context context) {
/* 21 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/* 22 */       .mandatory("transaction", TicketLiverpool.class);
/*    */     
/* 24 */     if (context.get("vtolStoreResponse") == null) {
/* 25 */       logger.debug("ProcessVentaEmpleadoMessageRule-VTOL_STORE_RESPONSE null");
/* 26 */       return null;
/*    */     } 
/*    */ 
/*    */     
/* 30 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */ 
/*    */     
/* 33 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/*    */ 
/*    */     
/* 36 */     int responseCode = getResponseCode(response);
/*    */ 
/*    */     
/* 39 */     String responseMessage = getResponseValue(response);
/*    */     
/* 41 */     logger.debug("responseCode: " + responseCode);
/*    */     
/* 43 */     if (responseCode != 1 && responseCode != 9 && 
/* 44 */       ticket != null) {
/* 45 */       ProcessMessageAbstractRule.messageErrorResponse(ticket, response, responseMessage, (String)context
/* 46 */           .get("account"), context);
/*    */     }
/*    */ 
/*    */     
/* 50 */     if (responseCode != 1) {
/* 51 */       if (responseCode == 2) {
/* 52 */         ArrayList arrayList = new ArrayList();
/* 53 */         arrayList.add(new Integer(responseCode));
/* 54 */         arrayList.add(new String(!responseMessage.equals("") ? responseMessage : "Sin respuesta"));
/* 55 */         throw BcBusinessExceptionFactory.create(11013, arrayList.toArray());
/*    */       } 
/* 57 */       List warningList = (List)context.get("warningList");
/* 58 */       Warning warning = new Warning();
/* 59 */       if (warningList == null) {
/* 60 */         warningList = new ArrayList();
/*    */       }
/* 62 */       ArrayList resp = new ArrayList();
/* 63 */       resp.add(new Integer(responseCode));
/* 64 */       resp.add(new String(responseMessage));
/* 65 */       warning.setMessage(Messages.get("error.CICS_ERROR_RESPONSE", resp.toArray()));
/* 66 */       warningList.add(warning);
/* 67 */       context.put("warningList", warningList);
/*    */     } 
/*    */ 
/*    */     
/* 71 */     context.put("employeeResponseMessage", responseMessage);
/* 72 */     context.put("employeeResponseCode", new Integer(responseCode));
/* 73 */     if (ticket != null) {
/* 74 */       ticket.getProperties().put("employeeResponseCode", new Integer(responseCode));
/*    */     }
/* 76 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessVentaEmpleadoMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */