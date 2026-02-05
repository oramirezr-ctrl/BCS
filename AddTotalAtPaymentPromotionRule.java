/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.promo;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.Ticket;
/*    */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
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
/*    */ 
/*    */ public class AddTotalAtPaymentPromotionRule
/*    */   extends BusinessAbstractRule
/*    */   implements Rule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 26 */     (new ContextAssertions(context)).mandatory("session", OperatorSession.class)
/* 27 */       .mandatory("transaction", Ticket.class);
/*    */ 
/*    */     
/* 30 */     TicketLiverpool ticketSplit = (TicketLiverpool)context.get("transaction");
/*    */ 
/*    */     
/* 33 */     OperatorSession session = (OperatorSession)context.get("session");
/* 34 */     TicketLiverpool ticketLiverpoolOriginal = (TicketLiverpool)session.getSerializedTransaction().getTransaction();
/*    */ 
/*    */     
/* 37 */     context.put("totalAtPayment", ticketLiverpoolOriginal.getTotal());
/*    */ 
/*    */     
/* 40 */     if (ticketLiverpoolOriginal.getSplitTickets().size() > 0) {
/* 41 */       context.put("totalAtPayment", ticketSplit.getTotal());
/*    */     }
/*    */     
/* 44 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\promo\AddTotalAtPaymentPromotionRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */