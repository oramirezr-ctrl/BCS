/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.monedero;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.MonederoRango;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import java.util.ArrayList;
/*    */ import java.util.List;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ConfirmDigitsMonederoRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 26 */     String numMonedero = (String)context.get("account");
/*    */     
/* 28 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*    */ 
/*    */     
/* 31 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*    */     
/* 33 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*    */     
/* 35 */     if (inputDto != null && inputType != null && inputType.is(EntryMethodData.MSR)) {
/* 36 */       String accountRob = Util.getMonederoRobustecido(inputDto.getTrack1(), inputDto.getTrack2());
/* 37 */       if (accountRob != null) {
/* 38 */         numMonedero = accountRob;
/*    */       }
/*    */     } 
/*    */     
/* 42 */     MonederoRango rango = null;
/*    */     
/* 44 */     if (storeOptions.isBlindaMonederoMode()) {
/* 45 */       rango = Util.validaRangoMonedero(numMonedero, storeOptions.getRangoMonederos());
/*    */     }
/*    */     
/* 48 */     if (rango == null) {
/* 49 */       return null;
/*    */     }
/*    */ 
/*    */     
/*    */     try {
/* 54 */       (new ContextAssertions(context)).mandatory("lastDigitsMonedero", String.class);
/* 55 */     } catch (Exception e) {
/* 56 */       FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("lastDigitsMonedero", "alphanumeric", "", "labelLastDigitsMonedero");
/*    */       
/* 58 */       fieldRequest.putAdditionalInformation("simpleInputImage1", rango.getImageName());
/* 59 */       fieldRequest.putAdditionalInformation("simpleInputImage2", rango.getImageName2());
/* 60 */       List miLista = new ArrayList();
/* 61 */       miLista.add(fieldRequest);
/* 62 */       throw new BcAdditionalDataRequiredException(miLista);
/*    */     } 
/*    */     
/* 65 */     String last5Digits = numMonedero.substring(numMonedero.length() - 5);
/* 66 */     String digitosMonedero = (String)context.get("lastDigitsMonedero");
/* 67 */     if (!last5Digits.equals(digitosMonedero)) {
/* 68 */       throw BcBusinessExceptionFactory.create(11262);
/*    */     }
/* 70 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\monedero\ConfirmDigitsMonederoRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */