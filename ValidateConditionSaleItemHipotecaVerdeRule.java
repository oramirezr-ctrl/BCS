/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.monedero;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*    */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.promo.SuggestedBenefit;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateConditionSaleItemHipotecaVerdeRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 20 */     if (context.get("forceReloadPage") != null)
/* 21 */       return null; 
/* 22 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/* 23 */     if (ticket.getAllSuggestedPromotion() == null || ticket.getAllSuggestedPromotion().size() == 0) {
/* 24 */       return null;
/*    */     }
/* 26 */     SuggestedBenefit suggestion = ticket.getAllSuggestedPromotion().get(0);
/*    */     
/* 28 */     if (ticket.isTrxHipotecaVerde() && ticket.getType().is(TransactionSubtype.SALE) && suggestion.isHipotecaVerde()) {
/* 29 */       for (int x = 0; x < ticket.getItemsWithoutAnnulled().size(); x++) {
/* 30 */         ItemTicketLiverpool itemTicket = ticket.getItemsWithoutAnnulled().get(x);
/*    */         
/* 32 */         if (itemTicket.getQuantity().greater(DecimalNumber.ONE))
/* 33 */           throw BcBusinessExceptionFactory.create(11569); 
/* 34 */         DecimalNumber contador = DecimalNumber.ZERO;
/*    */         
/* 36 */         for (int y = 0; y < ticket.getItemsWithoutAnnulled().size(); y++) {
/* 37 */           ItemTicketLiverpool itemTicketDos = ticket.getItemsWithoutAnnulled().get(y);
/* 38 */           if (itemTicket.getItem().getInternalCode().equals(itemTicketDos.getItem().getInternalCode())) {
/* 39 */             contador = contador.add(DecimalNumber.ONE);
/*    */           }
/*    */         } 
/*    */         
/* 43 */         if (contador.greater(DecimalNumber.ONE)) {
/* 44 */           throw BcBusinessExceptionFactory.create(11569);
/*    */         }
/*    */       } 
/*    */     }
/* 48 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\monedero\ValidateConditionSaleItemHipotecaVerdeRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */