/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class GeneratePointsMCFidelityMessageRule
/*    */   extends GenerateVtolStoreMessageRule
/*    */ {
/*    */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/* 17 */     boolean searchPuntosMasterCard = context.getBool("searchPuntosMasterCard", false);
/*    */     
/* 19 */     boolean reverse = context.getBool("rejectedTransaction", false);
/*    */ 
/*    */ 
/*    */     
/* 23 */     vtolStoreMessage.setTipo_mensaje("1");
/*    */     
/* 25 */     if (searchPuntosMasterCard) {
/*    */       
/* 27 */       vtolStoreMessage.setTipo_mensaje("0");
/* 28 */     } else if (reverse) {
/*    */       
/* 30 */       vtolStoreMessage.setTipo_mensaje("2");
/* 31 */       context.put("vtolStoreCreateEJReverse", Boolean.TRUE);
/*    */     } 
/*    */     
/* 34 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/* 35 */     if (ticket != null && ticket.getTransactionID() != null) {
/* 36 */       vtolStoreMessage.setIndicadores_1(ticket.getTransactionID().getTransactionNumber().toString());
/*    */     }
/* 38 */     vtolStoreMessage.setCodigo_trasaccion("61");
/*    */     
/* 40 */     DecimalNumber amount = DecimalNumber.ZERO;
/*    */     
/* 42 */     if (!searchPuntosMasterCard) {
/* 43 */       amount = (DecimalNumber)context.get("paymentAmount");
/*    */     }
/*    */     
/* 46 */     vtolStoreMessage.setMonto_regular(amount.newScale().toString().replaceAll("[.|,]", ""));
/*    */ 
/*    */     
/* 49 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*    */ 
/*    */     
/* 52 */     if (inputDTO.getInputMode() != null && inputDTO.getInputMode().equals(ConstantsLiverpool.PinpadConstant.SMART_CHIP)) {
/* 53 */       vtolStoreMessage.setTagsEMV(inputDTO.getTagsEMVPuntosMC());
/*    */     }
/*    */     
/* 56 */     vtolStoreMessage.setReferencia_ACC(inputDTO.getAccount());
/*    */     
/* 58 */     if (reverse && context.get("authorizationCode") != null) {
/* 59 */       vtolStoreMessage.setFuturo3(context.getString("authorizationCode"));
/*    */     }
/*    */     
/* 62 */     super.doItMessage(context, vtolStoreMessage);
/*    */     
/* 64 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GeneratePointsMCFidelityMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */