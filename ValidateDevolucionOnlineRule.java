/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateDevolucionOnlineRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 21 */   private Logger logger = Logger.getLogger(ValidateDevolucionOnlineRule.class);
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 25 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */     
/* 27 */     Boolean isNeedSendMsgVtol = Boolean.FALSE;
/*    */ 
/*    */     
/* 30 */     if (ticket.getType().is(TransactionSubtype.RETURN)) {
/*    */       
/* 32 */       String cardType = context.getString("cardPaymentCardType");
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */       
/* 40 */       boolean isTarjetaInterna = (cardType != null && (cardType.equalsIgnoreCase("dilisa") || cardType.equalsIgnoreCase("dilisaSuburbia") || cardType.equalsIgnoreCase("bancariaPropiaSuburbia") || cardType.equalsIgnoreCase("bancariaPropia") || cardType.equalsIgnoreCase("VALE_SUBURBIA")));
/*    */       
/* 42 */       if (isTarjetaInterna) {
/* 43 */         isNeedSendMsgVtol = Boolean.TRUE;
/*    */       } else {
/* 45 */         LiverpoolCardPrefix prefix = (LiverpoolCardPrefix)context.get("cardPrefix");
/* 46 */         StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*    */         
/* 48 */         this.logger.debug("context.getBool(ContextKeysLiverpool.IS_REFUND_PROSA, false):" + context
/* 49 */             .getBool("isRefundProsa", false));
/*    */         
/* 51 */         if (Util.isAdquirienteValido(Util.getAdquiriente(prefix, cardType), ticket.getStoreCode(), storeOptions
/* 52 */             .getDevolucionesOnline()) || context
/* 53 */           .getBool("isRefundProsa", false)) {
/* 54 */           isNeedSendMsgVtol = Boolean.TRUE;
/*    */         }
/*    */       } 
/*    */     } else {
/*    */       
/* 59 */       isNeedSendMsgVtol = Boolean.TRUE;
/*    */     } 
/*    */     
/* 62 */     context.put("isNeedSendMsgVtol", isNeedSendMsgVtol);
/* 63 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateDevolucionOnlineRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */