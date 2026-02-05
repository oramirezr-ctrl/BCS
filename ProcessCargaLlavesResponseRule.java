/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import ar.com.retailsolutions.common.util.Base64;
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import java.io.UnsupportedEncodingException;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessCargaLlavesResponseRule
/*    */   extends ProcessMessageAbstractRule
/*    */ {
/* 19 */   public static final Logger logger = Logger.getLogger(ProcessCargaLlavesResponseRule.class);
/*    */   
/*    */   static Class array$B;
/*    */   
/*    */   protected String doIt(Context context) {
/* 24 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B);
/*    */ 
/*    */     
/* 27 */     if (context.get("vtolStoreResponse") == null) {
/* 28 */       logger.debug("ProcessCargaLlavesResponseRule-VTOL_STORE_RESPONSE null");
/* 29 */       return null;
/*    */     } 
/*    */     
/* 32 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/* 33 */     logger.debug("::Consulta CargaLlaves:: response B64: " + Base64.encodeBytes(response));
/*    */     
/* 35 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/* 36 */     logger.debug("storeOptions : " + storeOptions.toString());
/*    */     
/* 38 */     int responseCode = (new Integer(getResponseCode(response))).intValue();
/* 39 */     logger.debug("responseCode : " + responseCode);
/* 40 */     if (responseCode != 1) {
/* 41 */       logger.debug("INVALID_TOKEN_EX : true");
/* 42 */       throw BcBusinessExceptionFactory.create(11188);
/*    */     } 
/*    */     
/* 45 */     String responseMessage = null;
/* 46 */     String codeMessage = null;
/* 47 */     String tokenEXResponse = null;
/*    */     try {
/* 49 */       logger.debug("responseCode:" + responseCode);
/* 50 */       responseMessage = getResponseValue(response);
/* 51 */       logger.debug("responseMessage : " + responseMessage);
/* 52 */       codeMessage = responseMessage.substring(0, 2);
/* 53 */       logger.debug("codeMessage : " + codeMessage);
/* 54 */       tokenEXResponse = getToken(response);
/* 55 */       logger.debug("tokenEXResponse : " + tokenEXResponse);
/* 56 */       context.put("tokenEx", tokenEXResponse);
/*    */     }
/* 58 */     catch (Exception e) {
/* 59 */       logger.error("No se puede leer el token de la respuesta de VTOL");
/* 60 */       logger.error("error.responseCode:" + responseCode);
/* 61 */       logger.error("error.responseMessage:" + responseMessage);
/* 62 */       logger.error("error.codeMessage:" + codeMessage);
/* 63 */       throw BcBusinessExceptionFactory.create(11188);
/*    */     } 
/* 65 */     return null;
/*    */   }
/*    */   
/*    */   public static String getToken(byte[] response) throws UnsupportedEncodingException {
/* 69 */     byte[] responseValue = new byte[78];
/* 70 */     logger.debug("response: " + response);
/* 71 */     logger.debug("responseValue: " + responseValue);
/* 72 */     System.arraycopy(response, 898, responseValue, 0, 78);
/* 73 */     logger.debug("response: " + response);
/* 74 */     logger.debug("responseValue: " + responseValue);
/* 75 */     String result = new String(responseValue);
/* 76 */     logger.debug(":CargaLlaves: token: " + result);
/*    */     
/* 78 */     return result;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessCargaLlavesResponseRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */