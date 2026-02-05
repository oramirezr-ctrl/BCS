/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class GenerateConsultaEstatusNIPMessageRule
/*    */   extends GenerateVtolStoreMessageRule
/*    */ {
/*    */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/* 14 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*    */     
/* 16 */     String account = inputDto.getAccount();
/*    */     
/* 18 */     vtolStoreMessage.setTipo_mensaje("0");
/*    */     
/* 20 */     vtolStoreMessage.setCodigo_trasaccion("16");
/* 21 */     vtolStoreMessage.setReferencia_ACC(account);
/*    */     
/* 23 */     super.doItMessage(context, vtolStoreMessage);
/* 24 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateConsultaEstatusNIPMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */