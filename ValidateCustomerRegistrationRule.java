/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.CustomerCdpResponse;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateCustomerRegistrationRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 16 */   private static final Logger logger = Logger.getLogger(ValidateCustomerRegistrationRule.class);
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 20 */     OperatorSession session = (OperatorSession)context.get("session");
/* 21 */     Transaction transaction = session.getSerializedTransaction().getTransaction();
/* 22 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)transaction;
/*    */     
/* 24 */     CustomerCdpResponse customerCdpResponse = ticketLiverpool.getCustomerCdpResponse();
/*    */     
/* 26 */     if (ticketLiverpool != null && !ticketLiverpool.hasGravityCustomer()) {
/* 27 */       if (customerCdpResponse.getIdTicketElectronico() != null) {
/* 28 */         String validateTicket = customerCdpResponse.getIdTicketElectronico();
/* 29 */         if (validateTicket != null && validateTicket.trim().length() > 0) {
/* 30 */           context.put("eicRequestType", new Integer(47));
/*    */         } else {
/* 32 */           context.put("eicRequestType", new Integer(48));
/*    */         } 
/* 34 */       } else if (ticketLiverpool.isNewCustomer() && Boolean.TRUE.equals(context.getBoolean("altaCliente", Boolean.FALSE))) {
/* 35 */         context.put("eicRequestType", new Integer(47));
/*    */       } 
/* 37 */       logger.error("Datos de cliente> " + customerCdpResponse);
/*    */     } 
/*    */     
/* 40 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateCustomerRegistrationRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */