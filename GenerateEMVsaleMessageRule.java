/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import java.io.ByteArrayOutputStream;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class GenerateEMVsaleMessageRule
/*    */   extends GenerateVtolStoreMessageRule
/*    */ {
/*    */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/* 20 */     boolean isRev40 = context.getBool("cardPaymentPinpadReverseForty", false);
/*    */     
/* 22 */     vtolStoreMessage.setMessage(new ByteArrayOutputStream(1024));
/* 23 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */     
/* 25 */     boolean isEglobalTransaction = false;
/*    */     
/* 27 */     if (ticket != null && ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION)) {
/* 28 */       isEglobalTransaction = true;
/*    */     }
/*    */     
/* 31 */     boolean searchPuntosBancomer = context.getBool("searchPuntosBancomer", false);
/*    */     
/* 33 */     boolean puntosBmerAccepted = context.getBool("puntosBancomerAccepted", false);
/*    */     
/* 35 */     boolean esReverso = context.getBool("cardPaymentNormalReverse", false);
/*    */     
/* 37 */     if (ticket != null && ticket.getType().is(TransactionSubtypeLiverpool.RETURN) && !esReverso && !isRev40) {
/* 38 */       vtolStoreMessage.setTipo_mensaje("6");
/* 39 */     } else if (isPuntosBmerCard(context) && (esReverso || isRev40)) {
/*    */       
/* 41 */       vtolStoreMessage.setTipo_mensaje("3");
/* 42 */       context.put("vtolStoreCreateEJReverse", Boolean.FALSE);
/* 43 */     } else if (searchPuntosBancomer) {
/* 44 */       vtolStoreMessage.setTipo_mensaje("8");
/* 45 */     } else if (puntosBmerAccepted) {
/*    */       
/* 47 */       vtolStoreMessage.setTipo_mensaje("9");
/* 48 */     } else if (isPuntosBmerCard(context)) {
/*    */       
/* 50 */       vtolStoreMessage.setTipo_mensaje("1");
/* 51 */     } else if (esReverso) {
/* 52 */       vtolStoreMessage.setTipo_mensaje("4");
/* 53 */       context.put("vtolStoreCreateEJReverse", Boolean.TRUE);
/* 54 */     } else if (isEglobalTransaction) {
/* 55 */       vtolStoreMessage.setTipo_mensaje("7");
/* 56 */     } else if (!isRev40 && !esReverso) {
/* 57 */       vtolStoreMessage.setTipo_mensaje("0");
/*    */     } else {
/* 59 */       vtolStoreMessage.setTipo_mensaje("4");
/* 60 */       context.put("vtolStoreCreateEJReverse", Boolean.FALSE);
/*    */     } 
/*    */     
/* 63 */     if (ticket != null) {
/* 64 */       if (isEglobalTransaction) {
/* 65 */         vtolStoreMessage.setIndicadores_1(StringUtils.leftPad(ticket.getOriginalTrxNumber(), 6, "0"));
/*    */       } else {
/* 67 */         vtolStoreMessage.setIndicadores_1(
/* 68 */             StringUtils.leftPad(ticket.getTransactionID().getTransactionNumber().toString(), 6, "0"));
/*    */       } 
/*    */     } else {
/* 71 */       vtolStoreMessage.setIndicadores_1(StringUtils.leftPad("", 6, "0"));
/*    */     } 
/* 73 */     vtolStoreMessage.setCodigo_trasaccion("60");
/* 74 */     super.doItMessage(context, vtolStoreMessage);
/*    */     
/* 76 */     return null;
/*    */   }
/*    */   
/*    */   private boolean isPuntosBmerCard(Context context) {
/* 80 */     LiverpoolCardPrefix prefix = (LiverpoolCardPrefix)context.get("cardPrefix");
/* 81 */     if (prefix != null && prefix.getPuntosBancomer().booleanValue()) {
/* 82 */       return prefix.getPuntosBancomer().booleanValue();
/*    */     }
/* 84 */     return context.getBool("isPuntosBancomerCard", false);
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateEMVsaleMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */