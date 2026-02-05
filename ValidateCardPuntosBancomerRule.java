/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.exception.ReadCardPaymentRequiredException;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.util.PinpadUtil;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateCardPuntosBancomerRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 26 */     (new ContextAssertions(context))
/* 27 */       .mandatory("entryMethod", EntryMethodData.class)
/* 28 */       .mandatory("cardPaymentResponseDto", InputMessageLiverpoolDTO.class);
/*    */     
/* 30 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*    */     
/* 32 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*    */ 
/*    */     
/* 35 */     if (inputType.is(EntryMethodData.KYD)) {
/* 36 */       throw BcBusinessExceptionFactory.create(11100);
/*    */     }
/*    */     
/* 39 */     boolean isPuntosBancomer = false;
/*    */     
/* 41 */     boolean isPuntosMasterCard = false;
/*    */     
/* 43 */     if (context.get("cardPrefix") != null) {
/* 44 */       LiverpoolCardPrefix prefix = (LiverpoolCardPrefix)context.get("cardPrefix");
/* 45 */       if (prefix.getPuntosBancomer() != null && prefix.getPuntosBancomer().booleanValue()) {
/* 46 */         isPuntosBancomer = true;
/* 47 */         context.put("isPuntosBancomerCard", Boolean.TRUE);
/* 48 */       } else if (prefix.getPuntosMasterCard() != null && prefix.getPuntosMasterCard().booleanValue()) {
/* 49 */         isPuntosMasterCard = true;
/* 50 */         context.put("isPuntosMasterCard", Boolean.TRUE);
/*    */       } 
/*    */     } 
/*    */     
/* 54 */     if (!isPuntosBancomer && !isPuntosMasterCard) {
/* 55 */       throw BcBusinessExceptionFactory.create(11182);
/*    */     }
/*    */ 
/*    */     
/* 59 */     if (EntryMethodData.PPAD.is(inputType) && inputDto != null && inputDto
/* 60 */       .getTokensBinExcepcion() == null && inputDto.getTrack2BinExcepcion() == null && inputDto
/* 61 */       .getTokens() == null && inputDto.getTrack1() == null && inputDto.getTrack2() == null)
/*    */     {
/* 63 */       throw new ReadCardPaymentRequiredException(context);
/*    */     }
/*    */     
/* 66 */     PinpadUtil.validate9F6E(context);
/*    */     
/* 68 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateCardPuntosBancomerRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */