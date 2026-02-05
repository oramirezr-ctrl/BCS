/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.i18n.Messages;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*    */ import java.util.ArrayList;
/*    */ import java.util.List;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateAccountTokaPayRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 27 */   private Logger logger = Logger.getLogger(ValidateAccountTokaPayRule.class);
/*    */   
/*    */   protected String doIt(Context context) {
/*    */     try {
/* 31 */       (new ContextAssertions(context)).mandatory("account", String.class);
/* 32 */     } catch (Exception e) {
/* 33 */       List fieldRequests = new ArrayList();
/* 34 */       List activeDevice = new ArrayList();
/* 35 */       FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("accountTokaPay", "alphanumeric", "account", "accountTokaPay");
/*    */ 
/*    */       
/* 38 */       fieldRequest.putAdditionalInformation("labelTitle", 
/* 39 */           Messages.get("label.required.labelCardAccountTokaPayTitle"));
/* 40 */       activeDevice.add(EntryMethodData.SCNR.toString());
/* 41 */       fieldRequest.putAdditionalInformation("activeDevice", activeDevice);
/* 42 */       fieldRequests.add(fieldRequest);
/* 43 */       throw new BcAdditionalDataRequiredException(fieldRequests);
/*    */     } 
/*    */ 
/*    */     
/* 47 */     if (StringUtils.isEmpty((String)context.get("account"))) {
/* 48 */       throw BcBusinessExceptionFactory.create(11808);
/*    */     }
/* 50 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ValidateAccountTokaPayRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */