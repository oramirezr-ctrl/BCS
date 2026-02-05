/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import org.apache.commons.lang.ArrayUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateTrxHipotecaVerde
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 20 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/* 21 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */     
/* 23 */     if (storeOptions.getHipotecaVerdeConfig() == null) {
/* 24 */       return null;
/*    */     }
/* 26 */     if (!ArrayUtils.contains((Object[])storeOptions.getHipotecaVerdeConfig().getStoreExcludedHV().split(","), ticket.getStoreCode().replaceFirst("^0*", "")) && 
/* 27 */       ArrayUtils.contains((Object[])storeOptions.getHipotecaVerdeConfig().getTrxValidasHipotecaverde().split(","), ticket.getAdditionalSubType().getCode() + "")) {
/* 28 */       boolean isTrxHipotecaVerde = false;
/* 29 */       for (int i = 0; i < ticket.getItemsWithoutAnnulled().size(); i++) {
/* 30 */         ItemTicketLiverpool itemTicket = ticket.getItemsWithoutAnnulled().get(i);
/* 31 */         if (((ItemLiverpool)itemTicket.getItem()).isHipotecaVerde()) {
/* 32 */           isTrxHipotecaVerde = true;
/*    */         } else {
/* 34 */           isTrxHipotecaVerde = false;
/*    */           break;
/*    */         } 
/*    */       } 
/* 38 */       ticket.setTrxHipotecaVerde(isTrxHipotecaVerde);
/* 39 */       context.put("isHipotecaVerde", new Boolean(isTrxHipotecaVerde));
/*    */     } 
/*    */     
/* 42 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateTrxHipotecaVerde.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */