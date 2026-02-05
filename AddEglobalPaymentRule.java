/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.PaymentTransactionLiverpool;
/*    */ import java.util.Map;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class AddEglobalPaymentRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 19 */     (new ContextAssertions(context)).mandatory("newPayment", PaymentTransactionLiverpool.class);
/*    */     
/* 21 */     PaymentTransactionLiverpool payment = (PaymentTransactionLiverpool)context.get("newPayment");
/*    */ 
/*    */     
/* 24 */     if (payment.getAdditionalData("prefix") == null) {
/* 25 */       LiverpoolCardPrefix cardPrefix = (LiverpoolCardPrefix)context.get("cardPrefix");
/* 26 */       payment.putAdditionalData("prefix", cardPrefix);
/* 27 */       if (cardPrefix != null && cardPrefix.getBankLiverpool() != null) {
/* 28 */         payment.putAdditionalData("bankdescription", cardPrefix
/* 29 */             .getBankLiverpool().getBankDesc());
/*    */       }
/*    */     } 
/*    */ 
/*    */     
/* 34 */     Map responseMap = (Map)context.get("cardPaymentResponseMap");
/* 35 */     if (responseMap != null && 
/* 36 */       responseMap.get("authorizationCode") != null) {
/* 37 */       payment.putAdditionalData("authorization_code", responseMap
/* 38 */           .get("authorizationCode"));
/*    */     }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */     
/* 45 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/* 46 */     if (inputDTO != null) {
/*    */ 
/*    */ 
/*    */       
/* 50 */       InputMessageLiverpoolDTO inputDtoOK = (InputMessageLiverpoolDTO)payment.getAdditionalData("ad_InputDto");
/* 51 */       if (inputDtoOK == null) {
/* 52 */         payment.putAdditionalData("ad_InputDto", inputDTO);
/* 53 */         inputDtoOK = inputDTO;
/*    */       } 
/*    */       
/* 56 */       if (inputDTO.getCriptograma() != null) {
/* 57 */         payment.putAdditionalData("ad_criptograma", inputDTO.getCriptograma());
/*    */       }
/*    */       
/* 60 */       if (inputDTO.getAppID() != null) {
/* 61 */         payment.putAdditionalData("ad_aid", inputDTO.getAppID());
/*    */       }
/*    */       
/* 64 */       if (inputDTO.getAppLabel() != null) {
/* 65 */         payment.putAdditionalData("ad_appLabel", inputDTO.getAppLabel());
/*    */       }
/*    */       
/* 68 */       if (inputDTO.getInputMode() != null) {
/* 69 */         payment.putAdditionalData("pinpad_input", inputDTO.getInputMode());
/*    */       }
/*    */       
/* 72 */       if (inputDTO.isAutografa()) {
/* 73 */         inputDtoOK.setAutografa(inputDTO.isAutografa());
/*    */       }
/*    */       
/* 76 */       if (inputDTO.isNip() || inputDTO.isFirmaElectronica()) {
/* 77 */         inputDtoOK.setNip(true);
/*    */       }
/*    */       
/* 80 */       EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*    */       
/* 82 */       if (inputType != null) {
/* 83 */         payment.putAdditionalData("inputType", inputType.toString());
/*    */       }
/*    */       
/* 86 */       if (inputDTO.getNombre() != null) {
/* 87 */         inputDtoOK.setNombre(inputDTO.getNombre());
/*    */       }
/*    */     } 
/*    */ 
/*    */ 
/*    */     
/* 93 */     context.put("terminalTenderConfig", payment.getTender());
/*    */     
/* 95 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\AddEglobalPaymentRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */