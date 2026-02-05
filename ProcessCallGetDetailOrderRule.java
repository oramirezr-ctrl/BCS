/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.oms;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessCallGetDetailOrderRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 18 */   private final Logger logger = Logger.getLogger(ProcessCallGetDetailOrderRule.class);
/*    */ 
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 23 */     TransactionSubtype subtype = (TransactionSubtype)context.get("transactionSubtype");
/* 24 */     TicketLiverpool ticket = null;
/*    */     
/* 26 */     if (context.get("transaction") != null && context
/* 27 */       .get("transaction") instanceof TicketLiverpool) {
/* 28 */       ticket = (TicketLiverpool)context.get("transaction");
/*    */     }
/*    */     
/* 31 */     if (context.get("tipoOMS") != null || (ticket != null && ticket
/* 32 */       .isTrxOms() && subtype.is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION) && (ticket
/* 33 */       .getTrxOmsMkpTypeBt() == null || !ticket.getTrxOmsMkpTypeBt().booleanValue()))) {
/*    */       
/* 35 */       boolean processGetOrderDetails = false;
/*    */       
/* 37 */       if (ticket != null && ticket.isExecuteOMSOrderDetail()) {
/* 38 */         processGetOrderDetails = false;
/* 39 */       } else if (context.get("noProcessGetOrderDetails") != null) {
/* 40 */         processGetOrderDetails = !context.getBool("noProcessGetOrderDetails", false);
/* 41 */       } else if (subtype.is(TransactionSubtypeLiverpool.RETURN)) {
/* 42 */         processGetOrderDetails = true;
/* 43 */       } else if (ticket != null && ticket.isTrxOms() && subtype.is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION)) {
/* 44 */         processGetOrderDetails = true;
/*    */       } 
/*    */       
/* 47 */       if (processGetOrderDetails) {
/* 48 */         if (ticket != null && ticket.isTrxOms() && subtype.is(TransactionSubtypeLiverpool.REFUND_MARKETPLACE_TRANSACTION))
/*    */         
/* 50 */         { this.logger.debug("---- REFUND MARKETPLACE TRANSACTION, BUT STILL CALLING OMS WEB SERVICE ----");
/* 51 */           context.put("eicRequestType", new Integer(54));
/* 52 */           this.logger.debug("---- RECEIVING THE RESPONSE OF CALLING TO GET ORDER DETAIL [ OMS WEB SERVICE ] ---- "); }
/* 53 */         else { if (ticket != null && ticket.isTrxOms() && ticket.is(TransactionSubtype.RETURN) && subtype
/* 54 */             .is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION)) {
/* 55 */             throw BcBusinessExceptionFactory.create(11649);
/*    */           }
/* 57 */           this.logger.debug("---- STARTING CALLING TO GET ORDER DETAIL [ OMS WEB SERVICE ] ---- ");
/* 58 */           context.put("eicRequestType", new Integer(54));
/* 59 */           this.logger.debug("---- RECEIVING THE RESPONSE OF CALLING TO GET ORDER DETAIL [ OMS WEB SERVICE ] ---- "); }
/*    */       
/*    */       }
/*    */     } 
/*    */     
/* 64 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\oms\ProcessCallGetDetailOrderRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */