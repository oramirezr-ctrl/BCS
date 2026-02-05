/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class GenerateRechargePhoneMessageRule
/*    */   extends GenerateVtolStoreMessageRule
/*    */ {
/*    */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/* 18 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/* 19 */       .mandatory("userName", String.class);
/*    */ 
/*    */     
/* 22 */     Boolean reverse = (Boolean)context.get("reversePayment", Boolean.FALSE);
/*    */ 
/*    */     
/* 25 */     if (reverse.booleanValue()) {
/* 26 */       vtolStoreMessage.setTipo_mensaje("4");
/*    */     } else {
/* 28 */       vtolStoreMessage.setTipo_mensaje("0");
/*    */     } 
/*    */     
/* 31 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */     
/* 33 */     vtolStoreMessage.setCodigo_trasaccion("86");
/*    */     
/* 35 */     String track2 = new String();
/* 36 */     if (ticket.getItemsWithoutAnnulled().size() >= 1) {
/* 37 */       ItemTicketLiverpool itemTicket = ticket.getItemsWithoutAnnulled().get(0);
/* 38 */       vtolStoreMessage.setMonto_regular(itemTicket.getExtendedPrice().toString().replaceAll("[,|.]", ""));
/* 39 */       vtolStoreMessage.setReferencia_ACC(itemTicket.getItem().getInternalCode());
/* 40 */       track2 = StringUtils.leftPad(StringUtils.right(itemTicket.getItem().getInternalCode(), 10), 10, "0");
/* 41 */       track2 = track2 + StringUtils.leftPad(StringUtils.right(ticket.getPhoneNumber(), 15), 15, "0");
/* 42 */       track2 = track2 + StringUtils.repeat("0", 13);
/*    */     } 
/*    */     
/* 45 */     vtolStoreMessage.setInfo_gral_terminos(StringUtils.rightPad("", 15, "0"));
/*    */     try {
/* 47 */       vtolStoreMessage.setInfo_gral_t2(track2.getBytes());
/* 48 */     } catch (Exception e) {
/* 49 */       this.logger.error("error: " + e, e);
/*    */     } 
/* 51 */     vtolStoreMessage.setConsecutivo_debito("1");
/*    */     
/* 53 */     super.doItMessage(context, vtolStoreMessage);
/*    */     
/* 55 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateRechargePhoneMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */