/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalTenderConfigLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*    */ import java.util.HashMap;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessTelephonicAuthorizationRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 27 */     (new ContextAssertions(context)).optional("cardPaymentAuthTel", String.class)
/* 28 */       .optional("cardPaymentResponseMap", HashMap.class)
/* 29 */       .optional("cardPaymentResponseDto", InputMessageLiverpoolDTO.class)
/* 30 */       .optional("entryMethod", EntryMethodData.class);
/*    */     
/* 32 */     String telephonicAuthorization = (String)context.get("cardPaymentAuthTel");
/* 33 */     HashMap responseMap = (HashMap)context.get("cardPaymentResponseMap");
/*    */     
/* 35 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/* 36 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/* 37 */     if (telephonicAuthorization != null && responseMap != null) {
/*    */       
/* 39 */       validateAuthorization(inputDto, telephonicAuthorization, inputType, context);
/*    */       
/* 41 */       responseMap.put("pinpadResponseCode", "00");
/* 42 */       responseMap.put("authorizationCode", telephonicAuthorization);
/* 43 */       responseMap.put("authorizationType", "APROBACION TELEFONICA");
/*    */     } 
/* 45 */     context.put("cardPaymentResponseMap", responseMap);
/* 46 */     return null;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   private void validateAuthorization(InputMessageLiverpoolDTO inputDto, String telephonicAuthorization, EntryMethodData inputType, Context context) {
/* 58 */     OperatorSession session = (OperatorSession)context.get("session");
/*    */ 
/*    */     
/* 61 */     if (telephonicAuthorization.equals("51037")) {
/* 62 */       session.addFieldRequest((FieldRequest)new FieldLiverpoolRequest("originalCardPaymentAuthorization", "dataType", "cardPaymentAuthTel", "cardPaymentAuthTel"));
/*    */ 
/*    */       
/* 65 */       throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*    */     } 
/*    */     
/* 68 */     if (inputDto != null && !inputDto.isDilisaVoucher() && 
/* 69 */       inputType != null && inputType.is(EntryMethodData.SCNR))
/*    */     {
/* 71 */       throw BcBusinessExceptionFactory.create(51037);
/*    */     }
/*    */ 
/*    */     
/* 75 */     if (telephonicAuthorization.equalsIgnoreCase("0") || StringUtils.isEmpty(telephonicAuthorization) || 
/* 76 */       !StringUtils.isNumeric(telephonicAuthorization)) {
/* 77 */       throw BcBusinessExceptionFactory.create(51037);
/*    */     }
/*    */     
/* 80 */     if (context.get("terminalTenderConfig") != null) {
/*    */       
/* 82 */       TerminalTenderConfigLiverpool terminalTenderConfig = (TerminalTenderConfigLiverpool)context.get("terminalTenderConfig");
/* 83 */       if (terminalTenderConfig.getGsaId() != null && terminalTenderConfig
/* 84 */         .getGsaId().intValue() == ConstantsLiverpoolModel.TenderConstants.CARD_TENDER_GSA.intValue() && telephonicAuthorization
/* 85 */         .length() > 6)
/* 86 */         throw BcBusinessExceptionFactory.create(51037); 
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ProcessTelephonicAuthorizationRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */