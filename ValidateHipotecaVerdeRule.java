/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.monedero;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateHipotecaVerdeRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 19 */     if (context.get("transaction") instanceof TicketLiverpool) {
/* 20 */       TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/* 21 */       if (Util.allowedTransactionHipotecaVerde(context) && (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.REFUND_HIPOTECA_VERDE) || ticket
/* 22 */         .getAdditionalSubType().is(TransactionSubtypeLiverpool.CANCEL_HIPOTECA_VERDE))) {
/* 23 */         ItemLiverpool itemLiverpool = (ItemLiverpool)context.get("itemLiverpool");
/*    */         
/* 25 */         if (itemLiverpool != null && !itemLiverpool.isHipotecaVerde()) {
/* 26 */           throw BcBusinessExceptionFactory.create(11485);
/*    */         }
/*    */       } 
/*    */     } 
/*    */     
/* 31 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\monedero\ValidateHipotecaVerdeRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */