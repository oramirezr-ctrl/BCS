/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import ar.com.retailsolutions.common.util.Base64;
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.operations.base.AbstractRule;
/*    */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.util.PinpadUtil;
/*    */ import java.io.UnsupportedEncodingException;
/*    */ import java.util.Map;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateResponseForceKeysRule
/*    */   extends AbstractRule
/*    */   implements Rule
/*    */ {
/* 22 */   private static final Logger logger = Logger.getLogger(ValidateResponseForceKeysRule.class);
/*    */   
/*    */   protected String doIt(Context context) {
/* 25 */     Map responseMap = (Map)context.get("cardPaymentResponseMap");
/* 26 */     String base64tokens = (String)responseMap.get("PINPAD_RESPONSE_TOKENS");
/* 27 */     String responseTokens = "";
/* 28 */     if (base64tokens != null) {
/*    */       try {
/* 30 */         responseTokens = new String(Base64.decode(base64tokens), "ISO-8859-1");
/* 31 */       } catch (UnsupportedEncodingException e) {
/* 32 */         logger.error("ValidateResponseForceKeysRule - Error:" + e, e);
/*    */       } 
/*    */     }
/*    */     
/* 36 */     if (PinpadUtil.getToken(responseTokens, "! EX").equals("")) {
/* 37 */       throw BcBusinessExceptionFactory.create(11188);
/*    */     }
/* 39 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateResponseForceKeysRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */