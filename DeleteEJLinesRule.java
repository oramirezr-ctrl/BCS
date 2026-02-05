/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import java.util.List;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class DeleteEJLinesRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 17 */     Transaction trx = (Transaction)context.get("transaction");
/*    */     
/* 19 */     if (trx != null && trx instanceof TicketLiverpool) {
/*    */       
/* 21 */       TicketLiverpool ticket = (TicketLiverpool)trx;
/* 22 */       OperatorSession session = (OperatorSession)context.get("session");
/*    */ 
/*    */       
/* 25 */       List ejLines = (List)session.getSerializedOptions().get("paymentEjLines");
/*    */       
/* 27 */       if (ejLines == null) {
/* 28 */         ejLines = (List)context.get("paymentEjLines");
/* 29 */       } else if (context.get("paymentEjLines") != null) {
/* 30 */         ejLines.addAll((List)context.get("paymentEjLines"));
/*    */       } 
/* 32 */       ticket.addMessageError(ejLines);
/*    */ 
/*    */       
/* 35 */       session.getSerializedOptions().set("paymentEjLines", null);
/*    */     } 
/*    */ 
/*    */     
/* 39 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\DeleteEJLinesRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */