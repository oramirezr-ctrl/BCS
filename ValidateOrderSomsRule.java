/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateOrderSomsRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 15 */   private static final Logger logger = Logger.getLogger(ValidateOrderSomsRule.class);
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 19 */     OperatorSession session = (OperatorSession)context.get("session");
/* 20 */     Transaction tx = session.getSerializedTransaction().getTransaction();
/*    */     
/* 22 */     if (tx == null) {
/* 23 */       return null;
/*    */     }
/*    */     
/* 26 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)tx;
/*    */ 
/*    */     
/* 29 */     if (ticketLiverpool.getSomsOrder() == null) {
/*    */       
/* 31 */       logger.debug("No es orden de SOMS");
/* 32 */       return null;
/*    */     } 
/*    */     
/* 35 */     if (ticketLiverpool.getSomsOrder().getSomsAccountNumber() != null) {
/* 36 */       context.put("eicRequestType", new Integer(50));
/*    */     }
/* 38 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateOrderSomsRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */