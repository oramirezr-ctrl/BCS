/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ import org.slf4j.Logger;
/*    */ import org.slf4j.LoggerFactory;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateCardsPaymentsRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 20 */   protected static final Logger logger = LoggerFactory.getLogger(ValidateCardsPaymentsRule.class);
/*    */ 
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 25 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*    */     
/* 27 */     Integer accountType = (Integer)context.get("accountType", new Integer(0));
/*    */     
/* 29 */     String cardType = (String)context.get("cardPaymentCardType", "");
/*    */     
/* 31 */     if (accountType.equals(new Integer(0)) && StringUtils.isEmpty(cardType) && inputDto != null && inputDto
/* 32 */       .getAccount() != null && inputDto.getAccount().length() < 13) {
/* 33 */       throw BcBusinessExceptionFactory.create(11386);
/*    */     }
/*    */     
/* 36 */     if (cardType.equals("extranjera") || cardType.equals("bancariaExterna")) {
/* 37 */       logger.debug("Lanzando digito verificador invalido ValidateCardsPaumentsRule");
/* 38 */       throw BcBusinessExceptionFactory.create(51055);
/*    */     } 
/*    */     
/* 41 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateCardsPaymentsRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */